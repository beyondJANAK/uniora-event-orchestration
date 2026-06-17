-- Run manually against uniora_db (psql -U uniora_admin -d uniora_db -f this_file.sql)
-- Migrates notification_template from the old single-channel shape (type/subject/body)
-- to the new multi-channel shape (email_subject/email_body/in_app_body/variables),
-- then seeds the three templates currently sent by the backend.

ALTER TABLE notification_template
    ADD COLUMN IF NOT EXISTS email_subject VARCHAR(255),
    ADD COLUMN IF NOT EXISTS email_body TEXT,
    ADD COLUMN IF NOT EXISTS in_app_body TEXT,
    ADD COLUMN IF NOT EXISTS variables VARCHAR(500);

ALTER TABLE notification_template
    DROP COLUMN IF EXISTS type,
    DROP COLUMN IF EXISTS subject,
    DROP COLUMN IF EXISTS body;

-- Ad-hoc/custom-message sends have no backing template row, so the FK must allow null.
ALTER TABLE notification_log
    ALTER COLUMN template_id DROP NOT NULL;

-- Clear any partial/old rows for these names before reseeding (safe to re-run)
DELETE FROM notification_template
WHERE name IN ('FORGOT_PASSWORD', 'WELCOME_VERIFY_EMAIL', 'WELCOME_SET_PASSWORD');

INSERT INTO notification_template
    (id, name, email_subject, email_body, in_app_body, variables, description, is_active, created_date, modified_date)
VALUES
    (nextval('notif_template_seq'), 'FORGOT_PASSWORD',
     'Reset your Uniora password',
     '<p>Hi {{userName}},</p><p>We received a request to reset your password. Click below to set a new one. This link expires in 15 minutes.</p><p><a href="{{resetLink}}">Reset Password</a></p><p>If you didn''t request this, you can safely ignore this email.</p>',
     'A password reset was requested for your account.',
     'userName,resetLink',
     'Sent when a user requests a password reset.',
     true, now(), now()),

    (nextval('notif_template_seq'), 'WELCOME_VERIFY_EMAIL',
     'Welcome to Uniora — verify your email',
     '<p>Hi {{userName}},</p><p>Welcome to Uniora! Please verify your email address to activate your account.</p><p><a href="{{verifyLink}}">Verify Email</a></p><p>This link expires in 24 hours.</p>',
     'Welcome to Uniora! Verify your email to activate your account.',
     'userName,verifyLink',
     'Sent on self-registration. Clicking the link verifies the email and activates the account.',
     true, now(), now()),

    (nextval('notif_template_seq'), 'WELCOME_SET_PASSWORD',
     'Welcome to Uniora — set your password',
     '<p>Hi {{userName}},</p><p>An account has been created for you on Uniora. Click below to set your password and activate your account.</p><p><a href="{{setPasswordLink}}">Set Password</a></p><p>This link expires in 48 hours.</p>',
     'Your Uniora account is ready. Set your password to activate it.',
     'userName,setPasswordLink',
     'Sent when an admin creates a user account. Clicking the link lets them set a password, which activates and verifies the account.',
     true, now(), now());
