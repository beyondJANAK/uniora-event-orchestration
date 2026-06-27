-- Run manually against uniora_db
DELETE FROM notification_template WHERE name = 'REFUND_PROCESSED';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'REFUND_PROCESSED',
     'Your refund for booking {{bookingNumber}} has been processed',
     '<p>Hi {{userName}},</p><p>Your refund for booking <strong>{{bookingNumber}}</strong> ({{eventTitle}}) has been processed.</p><p><strong>Note:</strong> {{refundNote}}</p><p>Please allow a few business days for the amount to appear in your account.</p>',
     'Refund for booking {{bookingNumber}} has been processed.',
     'userName,bookingNumber,eventTitle,refundNote',
     'Sent to customers when an admin marks their booking as refunded.',
     true, now(), now());
