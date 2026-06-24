-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Seeds the STAFF_REMOVED template, sent when an organizer removes a staff member
-- from an event so they don't show up unaware on event day.

DELETE FROM notification_template
WHERE name = 'STAFF_REMOVED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'STAFF_REMOVED',
     'Your access to {{eventTitle}} has been removed',
     '<p>Hi {{userName}},</p><p>You have been removed as a <strong>{{eventRole}}</strong> for <strong>{{eventTitle}}</strong> by the organizer.</p><p>You no longer have access to sign in for this event.</p>',
     'You have been removed as {{eventRole}} for {{eventTitle}}.',
     'userName,eventTitle,eventRole',
     'Sent when an organizer removes a staff member from an event.',
     true, now(), now());
