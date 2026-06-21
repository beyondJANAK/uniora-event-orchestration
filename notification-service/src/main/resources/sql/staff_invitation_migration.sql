-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Allows notification_log rows for recipients with no auth-service account (event staff invited
-- by email/phone only), and seeds the STAFF_INVITATION template.

ALTER TABLE notification_log
    ALTER COLUMN user_id DROP NOT NULL;

ALTER TABLE notification_log
    ADD COLUMN IF NOT EXISTS recipient_email VARCHAR(255);

DELETE FROM notification_template
WHERE name = 'STAFF_INVITATION';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'STAFF_INVITATION',
     'You''ve been invited to help run {{eventTitle}}',
     '<p>Hi {{userName}},</p><p>You''ve been invited as a <strong>{{eventRole}}</strong> for <strong>{{eventTitle}}</strong>.</p><p><a href="{{staffAccessLink}}">View invitation</a></p><p>This link expires 24 hours after the event ends.</p>',
     'You''ve been invited as {{eventRole}} for {{eventTitle}}.',
     'userName,eventTitle,eventRole,staffAccessLink',
     'Sent when an organizer or event manager assigns someone to staff an event.',
     true, now(), now());
