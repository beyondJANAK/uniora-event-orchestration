CREATE TABLE IF NOT EXISTS audit_logs (
                                          id               BIGSERIAL PRIMARY KEY,
                                          table_name       TEXT        NOT NULL,
                                          reference_id     TEXT        NOT NULL,
                                          rel_id           oid         NOT NULL,
                                          action           TEXT        NOT NULL CHECK (action IN ('INSERT','UPDATE','DELETE','TRUNCATE')),
    action_by        TEXT        NOT NULL,
    action_date      TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    txid             BIGINT      NOT NULL DEFAULT txid_current(),
    application_name TEXT        DEFAULT current_setting('application_name', true),
    ip_address       INET        DEFAULT inet_client_addr(),
    row_data         JSONB,
    changed_fields   JSONB,
    new_data         JSONB
    );

-- Additive, nullable context columns (safe on existing installations).
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS urn         TEXT;
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS end_user_ip INET;

CREATE INDEX IF NOT EXISTS idx_audit_table_name   ON audit_logs (table_name);
CREATE INDEX IF NOT EXISTS idx_audit_reference_id ON audit_logs (reference_id);
CREATE INDEX IF NOT EXISTS idx_audit_action_date  ON audit_logs (action_date);
CREATE INDEX IF NOT EXISTS idx_audit_rel_id       ON audit_logs (rel_id);
CREATE INDEX IF NOT EXISTS idx_audit_action_by    ON audit_logs (action_by);
CREATE INDEX IF NOT EXISTS idx_audit_row_data_gin ON audit_logs USING gin (row_data);
-- Matches: WHERE table_name = ? AND reference_id = ? ORDER BY action_date DESC
CREATE INDEX IF NOT EXISTS idx_audit_history      ON audit_logs (table_name, reference_id, action_date DESC);

REVOKE ALL ON audit_logs FROM PUBLIC;
-- For a dedicated application role, keep the log append-only at the grant level too:
-- GRANT SELECT, INSERT ON audit_logs TO uniora_app_role;
-- REVOKE UPDATE, DELETE, TRUNCATE ON audit_logs FROM uniora_app_role;

-- -------------------------------------------------------------------------------------
-- Immutability guard: audit rows can never be updated or deleted through SQL.
-- (Retention cleanup must go through purge_audit_logs(), which disables the guard
--  inside its own transaction.)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION audit_logs_block_mutation() RETURNS TRIGGER AS $body$
BEGIN
    IF current_setting('audit.allow_purge', true) = 'on' THEN
        RETURN OLD;
END IF;
    RAISE EXCEPTION 'audit_logs is append-only (attempted %)', TG_OP;
END;
$body$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS audit_logs_immutable ON audit_logs;
CREATE TRIGGER audit_logs_immutable
    BEFORE UPDATE OR DELETE ON audit_logs
    FOR EACH ROW EXECUTE FUNCTION audit_logs_block_mutation();

-- -------------------------------------------------------------------------------------
-- Sensitive-key redaction. Any JSON key containing these fragments is masked.
-- Extend the list per project (card numbers, secrets, api keys, ...).
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION audit_redact(payload JSONB) RETURNS JSONB AS $body$
SELECT CASE
           WHEN payload IS NULL THEN NULL
           ELSE (
               SELECT COALESCE(jsonb_object_agg(
                                   key,
                                       CASE
                                           WHEN key ~* '(password|token|secret|otp|credential)' THEN to_jsonb('***REDACTED***'::text)
                                           ELSE value
                                           END), '{}'::jsonb)
               FROM jsonb_each(payload)
           )
           END;
$body$ LANGUAGE sql IMMUTABLE;

-- -------------------------------------------------------------------------------------
-- Row-change trigger function.
-- action_by resolution order:
--   1. transaction-local setting audit.app_user_id (application-provided context)
--   2. NEW/OLD modified_by / created_by columns (populated by JPA auditing)
--   3. 'SYSTEM'
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION if_modified_func() RETURNS TRIGGER AS $body$
DECLARE
v_old_data     JSONB;
    v_new_data     JSONB;
    v_changed      JSONB;
    v_action_by    TEXT;
    v_reference_id TEXT;
    v_ctx_user     TEXT := NULLIF(current_setting('audit.app_user_id', true), '');
    v_urn          TEXT := NULLIF(current_setting('audit.urn', true), '');
    v_end_user_ip  INET := NULLIF(current_setting('audit.client_ip', true), '')::inet;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        v_old_data := to_jsonb(OLD);
        v_new_data := to_jsonb(NEW);

        v_changed := (SELECT jsonb_object_agg(key, value)
                      FROM jsonb_each(v_new_data)
                      WHERE v_old_data -> key IS DISTINCT FROM value);

        -- Skip no-op updates: nothing actually changed.
        IF v_changed IS NULL THEN
            RETURN NEW;
END IF;

        v_reference_id := COALESCE(v_new_data ->> 'id', v_old_data ->> 'id');
        v_action_by := COALESCE(v_ctx_user, v_new_data ->> 'modified_by', v_new_data ->> 'created_by', 'SYSTEM');

INSERT INTO audit_logs
(table_name, reference_id, rel_id, action, action_by, row_data, changed_fields, new_data, urn, end_user_ip)
VALUES (
           TG_TABLE_NAME, v_reference_id, TG_RELID, 'UPDATE', v_action_by,
           audit_redact(v_old_data),
           audit_redact(v_changed),
           audit_redact(v_new_data),
           v_urn, v_end_user_ip
       );
RETURN NEW;

ELSIF TG_OP = 'DELETE' THEN
        v_old_data := to_jsonb(OLD);
        v_reference_id := v_old_data ->> 'id';
        v_action_by := COALESCE(v_ctx_user, v_old_data ->> 'modified_by', v_old_data ->> 'created_by', 'SYSTEM');

INSERT INTO audit_logs (table_name, reference_id, rel_id, action, action_by, row_data, urn, end_user_ip)
VALUES (TG_TABLE_NAME, v_reference_id, TG_RELID, 'DELETE', v_action_by, audit_redact(v_old_data), v_urn, v_end_user_ip);
RETURN OLD;

ELSIF TG_OP = 'INSERT' THEN
        v_new_data := to_jsonb(NEW);
        v_reference_id := v_new_data ->> 'id';
        v_action_by := COALESCE(v_ctx_user, v_new_data ->> 'created_by', v_new_data ->> 'modified_by', 'SYSTEM');

INSERT INTO audit_logs (table_name, reference_id, rel_id, action, action_by, new_data, urn, end_user_ip)
VALUES (TG_TABLE_NAME, v_reference_id, TG_RELID, 'INSERT', v_action_by, audit_redact(v_new_data), v_urn, v_end_user_ip);
RETURN NEW;
END IF;

RETURN NULL;
END;
$body$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = pg_catalog, public;

CREATE OR REPLACE FUNCTION if_truncated_func() RETURNS TRIGGER AS $body$
DECLARE
v_action_by TEXT := COALESCE(NULLIF(current_setting('audit.app_user_id', true), ''), session_user);
BEGIN
INSERT INTO audit_logs (table_name, reference_id, rel_id, action, action_by)
VALUES (TG_TABLE_NAME, '*', TG_RELID, 'TRUNCATE', v_action_by);
RETURN NULL;
END;
$body$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = pg_catalog, public;

-- -------------------------------------------------------------------------------------
-- Attach helpers (unchanged behavior from the original file).
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION audit_table(target_table regclass) RETURNS void AS $body$
BEGIN
EXECUTE format('DROP TRIGGER IF EXISTS audit_trigger_row ON %s', target_table);
EXECUTE format('DROP TRIGGER IF EXISTS audit_trigger_stmt ON %s', target_table);

EXECUTE format(
        'CREATE TRIGGER audit_trigger_row
         AFTER INSERT OR UPDATE OR DELETE ON %s
         FOR EACH ROW EXECUTE FUNCTION if_modified_func()',
        target_table);

EXECUTE format(
        'CREATE TRIGGER audit_trigger_stmt
         AFTER TRUNCATE ON %s
         FOR EACH STATEMENT EXECUTE FUNCTION if_truncated_func()',
        target_table);
END;
$body$ LANGUAGE plpgsql;

DO $$
DECLARE
r RECORD;
BEGIN
FOR r IN
SELECT schemaname, tablename
FROM pg_tables
WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
  AND tablename <> 'audit_logs'
    LOOP
        PERFORM audit_table(format('%I.%I', r.schemaname, r.tablename)::regclass);
RAISE NOTICE 'Audited: %.%', r.schemaname, r.tablename;
END LOOP;
END;
$$;

CREATE OR REPLACE FUNCTION audit_new_table() RETURNS event_trigger AS $body$
DECLARE
obj RECORD;
BEGIN
FOR obj IN SELECT * FROM pg_event_trigger_ddl_commands()
                             LOOP
    IF obj.command_tag = 'CREATE TABLE'
            AND obj.schema_name NOT IN ('pg_catalog', 'information_schema')
            AND obj.objid::regclass::text NOT LIKE '%audit_logs'
        THEN
            PERFORM audit_table(obj.objid::regclass);
RAISE NOTICE 'Auto-audited new table: %', obj.objid::regclass;
END IF;
END LOOP;
END;
$body$ LANGUAGE plpgsql;

DROP EVENT TRIGGER IF EXISTS audit_new_table_trigger;
CREATE EVENT TRIGGER audit_new_table_trigger
    ON ddl_command_end
    WHEN TAG IN ('CREATE TABLE')
EXECUTE FUNCTION audit_new_table();

-- -------------------------------------------------------------------------------------
-- Related-history helper (unchanged from the original file).
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION related_history(
    p_schema TEXT,
    p_table  TEXT,
    p_id     TEXT
) RETURNS TABLE (
    via_table    TEXT,
    via_column   TEXT,
    log_id       BIGINT,
    action       TEXT,
    action_by    TEXT,
    action_date  TIMESTAMPTZ,
    row_data     JSONB,
    new_data     JSONB
) AS $body$
DECLARE
r RECORD;
BEGIN
FOR r IN
SELECT
    tc.table_name    AS child_table,
    kcu.column_name  AS fk_column
FROM information_schema.table_constraints tc
         JOIN information_schema.constraint_column_usage ccu
              ON tc.constraint_name = ccu.constraint_name AND tc.table_schema = ccu.table_schema
         JOIN information_schema.key_column_usage kcu
              ON tc.constraint_name = kcu.constraint_name AND tc.table_schema = kcu.table_schema
WHERE tc.constraint_type = 'FOREIGN KEY'
  AND ccu.table_schema = p_schema
  AND ccu.table_name   = p_table
    LOOP
        RETURN QUERY EXECUTE format(
                $q$
                SELECT %L::text, %L::text, id, action, action_by, action_date, row_data, new_data
                FROM audit_logs
                WHERE table_name = %L
                  AND (
                        (row_data ->> %L) = %L
                     OR (new_data ->> %L) = %L
                  )
                $q$,
                r.child_table, r.fk_column,
                r.child_table,
                r.fk_column, p_id,
                r.fk_column, p_id
        );
END LOOP;

RETURN QUERY
SELECT table_name, 'id'::text, id, action, action_by, action_date, row_data, new_data
FROM audit_logs
WHERE table_name = p_table AND reference_id = p_id;
END;
$body$ LANGUAGE plpgsql STABLE;

-- -------------------------------------------------------------------------------------
-- Retention: delete audit rows older than the given interval.
-- Example: SELECT purge_audit_logs(interval '18 months');
-- For very high volumes prefer native partitioning by month on action_date and
-- DROP PARTITION instead of DELETE.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION purge_audit_logs(retention INTERVAL) RETURNS BIGINT AS $body$
DECLARE
v_deleted BIGINT;
BEGIN
    PERFORM set_config('audit.allow_purge', 'on', true);
DELETE FROM audit_logs WHERE action_date < clock_timestamp() - retention;
GET DIAGNOSTICS v_deleted = ROW_COUNT;
PERFORM set_config('audit.allow_purge', 'off', true);
RETURN v_deleted;
END;
$body$ LANGUAGE plpgsql;
