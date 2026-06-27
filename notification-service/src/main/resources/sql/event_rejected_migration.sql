-- Run manually against uniora_db
DELETE FROM notification_template WHERE name = 'EVENT_REJECTED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'EVENT_REJECTED',
     'Your event "{{eventTitle}}" needs some changes',
     '<p>Hi {{userName}},</p><p>Your event <strong>{{eventTitle}}</strong> could not be approved at this time.</p><p><strong>Reason:</strong> {{rejectionReason}}</p><p>Please update your event and resubmit it for approval.</p>',
     'Your event "{{eventTitle}}" was not approved: {{rejectionReason}}',
     'userName,eventTitle,rejectionReason',
     'Sent to the organizer when an admin rejects their event.',
     true, now(), now());
