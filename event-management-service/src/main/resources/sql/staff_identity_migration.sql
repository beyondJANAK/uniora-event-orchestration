-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql) AFTER
-- booting event-management-service at least once with ddl-auto=update (so Hibernate has already
-- created the new staff_identity/staff_activity_log tables and added the new event_staff columns:
-- staff_identity_id, invitation_token, invitation_expires_at, assignment_start_at, assignment_end_at).
--
-- This cleans up the now-unused legacy event_staff columns from the pre-redesign,
-- account-coupled staff model. Safe to run even if some of these columns don't exist.

ALTER TABLE event_staff
    DROP COLUMN IF EXISTS user_id,
    DROP COLUMN IF EXISTS full_name,
    DROP COLUMN IF EXISTS email,
    DROP COLUMN IF EXISTS phone,
    DROP COLUMN IF EXISTS access_token,
    DROP COLUMN IF EXISTS access_expires_at;

-- EVENT_MANAGER was dropped from the EventRole enum (VOLUNTEER + GATE_KEEPER only now).
-- Hibernate's ddl-auto=update never touches existing CHECK constraints, so this must be
-- applied manually. Reassign any existing EVENT_MANAGER rows before tightening the constraint.
UPDATE event_staff SET event_role = 'VOLUNTEER' WHERE event_role = 'EVENT_MANAGER';

ALTER TABLE event_staff DROP CONSTRAINT IF EXISTS event_staff_event_role_check;
ALTER TABLE event_staff ADD CONSTRAINT event_staff_event_role_check
    CHECK (event_role IN ('VOLUNTEER', 'GATE_KEEPER'));
