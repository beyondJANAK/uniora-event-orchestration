-- Run manually against uniora_db
DELETE FROM notification_template WHERE name = 'BOOKING_CANCELLED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'BOOKING_CANCELLED',
     'Your booking for {{eventTitle}} has been cancelled',
     '<p>Hi {{userName}},</p><p>Your booking <strong>{{bookingNumber}}</strong> for <strong>{{eventTitle}}</strong> has been cancelled.</p><p>If you paid for this booking, our team will process your refund to the account you provided. You will be contacted if we need any further details.</p>',
     'Booking {{bookingNumber}} for {{eventTitle}} has been cancelled.',
     'userName,bookingNumber,eventTitle',
     'Sent when a customer cancels a confirmed or pending booking.',
     true, now(), now());
