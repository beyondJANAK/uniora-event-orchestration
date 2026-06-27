-- Run manually against uniora_db
DELETE FROM notification_template WHERE name = 'EVENT_APPROVED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'EVENT_APPROVED',
     'Your event "{{eventTitle}}" has been approved and is now live',
     '<p>Hi {{userName}},</p><p>Great news! Your event <strong>{{eventTitle}}</strong> has been reviewed and approved by our team. It is now publicly visible on Uniora and open for bookings.</p>',
     'Your event "{{eventTitle}}" is approved and live.',
     'userName,eventTitle',
     'Sent to the organizer when an admin approves their event.',
     true, now(), now());
