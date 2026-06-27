-- Run manually against uniora_db
DELETE FROM notification_template WHERE name = 'EVENT_CANCELLED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'EVENT_CANCELLED',
     '{{eventTitle}} has been cancelled',
     '<p>Hi {{userName}},</p><p>We regret to inform you that <strong>{{eventTitle}}</strong> has been cancelled by the organizer.</p><p>Your booking <strong>{{bookingNumber}}</strong> has been automatically cancelled.</p><p>If you made a payment, a refund will be processed by the organizer. Please allow a few business days for the amount to be returned to your account. If you have not received your refund within 7 business days, please contact the organizer or reach out to our support team.</p>',
     '{{eventTitle}} has been cancelled. Your booking {{bookingNumber}} is cancelled.',
     'userName,eventTitle,bookingNumber',
     'Sent to customers when an organizer cancels an event with active bookings.',
     true, now(), now());
