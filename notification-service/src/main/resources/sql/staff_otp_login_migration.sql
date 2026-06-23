-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Seeds the STAFF_OTP_LOGIN template used by event-management-service's OTP-based staff login.

DELETE FROM notification_template
WHERE name = 'STAFF_OTP_LOGIN';

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'STAFF_OTP_LOGIN',
     'Your Uniora staff login code',
     '<p>Hi {{userName}},</p><p>Your one-time login code is:</p><p style="font-size:24px;font-weight:bold;letter-spacing:4px;">{{otp}}</p><p>This code expires in 5 minutes and can only be used once. If you didn''t request this, you can safely ignore this email.</p>',
     'Your staff login code is {{otp}}. It expires in 5 minutes.',
     'userName,otp',
     'Sent when staff (event manager/volunteer/gate keeper) requests an OTP to log in.',
     true, now(), now());
