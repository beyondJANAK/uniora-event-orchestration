-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Seeds the BOOKING_CONFIRMED template, sent once a customer's payment for an event
-- booking is verified and the booking moves to CONFIRMED.

DELETE FROM notification_template
WHERE name = 'BOOKING_CONFIRMED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'BOOKING_CONFIRMED',
     'Your booking for {{eventTitle}} is confirmed',
     '<p>Hi {{userName}},</p><p>Your booking <strong>{{bookingNumber}}</strong> for <strong>{{eventTitle}}</strong> is confirmed.</p><p>Total paid: <strong>{{totalAmount}}</strong>.</p><p>You can view your ticket details and download your receipt anytime from your account.</p>',
     'Booking {{bookingNumber}} for {{eventTitle}} confirmed - paid {{totalAmount}}.',
     'userName,bookingNumber,eventTitle,totalAmount',
     'Sent when a customer''s booking payment is verified and confirmed.',
     true, now(), now());
