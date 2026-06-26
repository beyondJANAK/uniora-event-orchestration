-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Seeds the PAYOUT_PROCESSED template, sent to an organizer when an admin records
-- a payout settling their accumulated net earnings.

DELETE FROM notification_template
WHERE name = 'PAYOUT_PROCESSED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'PAYOUT_PROCESSED',
     'Your payout of {{amount}} has been processed',
     '<p>Hi {{userName}},</p><p>A payout of <strong>{{amount}}</strong> covering <strong>{{bookingCount}}</strong> booking(s) has been processed to your registered payout account.</p><p>If you have any questions about this payout, please contact support.</p>',
     'Payout of {{amount}} for {{bookingCount}} booking(s) processed.',
     'userName,amount,bookingCount',
     'Sent when an admin records a payout settling an organizer''s pending earnings.',
     true, now(), now());
