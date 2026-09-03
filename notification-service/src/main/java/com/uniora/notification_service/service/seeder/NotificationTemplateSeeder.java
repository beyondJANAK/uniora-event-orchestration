package com.uniora.notification_service.service.seeder;

import com.uniora.notification_service.entity.NotificationTemplate;
import com.uniora.notification_service.repo.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationTemplateSeeder {

    private final NotificationTemplateRepository templateRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        try {
            seedTemplate(
                    "FORGOT_PASSWORD",
                    "Reset your Uniora password",
                    "<p>Hi {{userName}},</p><p>We received a request to reset your password. Click below to set a new one. This link expires in 15 minutes.</p><p><a href=\"{{resetLink}}\">Reset Password</a></p><p>If you didn't request this, you can safely ignore this email.</p>",
                    "A password reset was requested for your account.",
                    "userName,resetLink",
                    "Sent when a user requests a password reset."
            );
            seedTemplate(
                    "WELCOME_VERIFY_EMAIL",
                    "Welcome to Uniora — verify your email",
                    "<p>Hi {{userName}},</p><p>Welcome to Uniora! Please verify your email address to activate your account.</p><p><a href=\"{{verifyLink}}\">Verify Email</a></p><p>This link expires in 24 hours.</p>",
                    "Welcome to Uniora! Verify your email to activate your account.",
                    "userName,verifyLink",
                    "Sent on self-registration. Clicking the link verifies the email and activates the account."
            );
            seedTemplate(
                    "WELCOME_SET_PASSWORD",
                    "Welcome to Uniora — set your password",
                    "<p>Hi {{userName}},</p><p>An account has been created for you on Uniora. Click below to set your password and activate your account.</p><p><a href=\"{{setPasswordLink}}\">Set Password</a></p><p>This link expires in 48 hours.</p>",
                    "Your Uniora account is ready. Set your password to activate it.",
                    "userName,setPasswordLink",
                    "Sent when an admin creates a user account. Clicking the link lets them set a password, which activates and verifies the account."
            );
            seedTemplate(
                    "STAFF_INVITATION",
                    "You've been invited to help run {{eventTitle}}",
                    "<p>Hi {{userName}},</p><p>You've been invited as a <strong>{{eventRole}}</strong> for <strong>{{eventTitle}}</strong>.</p><p><a href=\"{{staffAccessLink}}\">View invitation</a></p><p>This link expires 24 hours after the event ends.</p>",
                    "You've been invited as {{eventRole}} for {{eventTitle}}.",
                    "userName,eventTitle,eventRole,staffAccessLink",
                    "Sent when an organizer or event manager assigns someone to staff an event."
            );
            seedTemplate(
                    "STAFF_OTP_LOGIN",
                    "Your Uniora staff login code",
                    "<p>Hi {{userName}},</p><p>Your one-time login code is:</p><p style=\"font-size:24px;font-weight:bold;letter-spacing:4px;\">{{otp}}</p><p>This code expires in 5 minutes and can only be used once. If you didn't request this, you can safely ignore this email.</p>",
                    "Your staff login code is {{otp}}. It expires in 5 minutes.",
                    "userName,otp",
                    "Sent when staff requests an OTP to log in to the event portal."
            );
            seedTemplate(
                    "STAFF_REMOVED",
                    "Your access to {{eventTitle}} has been removed",
                    "<p>Hi {{userName}},</p><p>You have been removed as a <strong>{{eventRole}}</strong> for <strong>{{eventTitle}}</strong> by the organizer.</p><p>You no longer have access to sign in for this event.</p>",
                    "You have been removed as {{eventRole}} for {{eventTitle}}.",
                    "userName,eventTitle,eventRole",
                    "Sent when an organizer removes a staff member from an event."
            );
            seedTemplate(
                    "BOOKING_CONFIRMED",
                    "Your booking for {{eventTitle}} is confirmed",
                    "<p>Hi {{userName}},</p><p>Your booking <strong>{{bookingNumber}}</strong> for <strong>{{eventTitle}}</strong> is confirmed.</p><p>Total paid: <strong>{{totalAmount}}</strong>.</p><p>You can view your ticket details and download your receipt anytime from your account.</p>",
                    "Booking {{bookingNumber}} for {{eventTitle}} confirmed - paid {{totalAmount}}.",
                    "userName,bookingNumber,eventTitle,totalAmount",
                    "Sent when a customer's booking payment is verified and confirmed."
            );
            seedTemplate(
                    "PAYOUT_PROCESSED",
                    "Your payout of {{amount}} has been processed",
                    "<p>Hi {{userName}},</p><p>A payout of <strong>{{amount}}</strong> covering <strong>{{bookingCount}}</strong> booking(s) has been processed to your registered payout account.</p><p>If you have any questions about this payout, please contact support.</p>",
                    "Payout of {{amount}} for {{bookingCount}} booking(s) processed.",
                    "userName,amount,bookingCount",
                    "Sent when an admin records a payout settling an organizer's pending earnings."
            );
            seedTemplate(
                    "BOOKING_CANCELLED",
                    "Your booking for {{eventTitle}} has been cancelled",
                    "<p>Hi {{userName}},</p><p>Your booking <strong>{{bookingNumber}}</strong> for <strong>{{eventTitle}}</strong> has been cancelled.</p><p>If you're expecting a refund, it will be processed to your registered refund account.</p>",
                    "Booking {{bookingNumber}} for {{eventTitle}} has been cancelled.",
                    "userName,bookingNumber,eventTitle",
                    "Sent when a customer cancels their own booking."
            );
            seedTemplate(
                    "TICKET_TRANSFERRED",
                    "Your ticket for {{eventTitle}} has been transferred",
                    "<p>Hi {{userName}},</p><p>Booking <strong>{{bookingNumber}}</strong> for <strong>{{eventTitle}}</strong> has been transferred to <strong>{{newName}}</strong>.</p>",
                    "Booking {{bookingNumber}} for {{eventTitle}} transferred to {{newName}}.",
                    "userName,bookingNumber,eventTitle,newName",
                    "Sent to both the previous and new ticket holder when a booking is transferred."
            );
            seedTemplate(
                    "TICKET_CHECKED_IN",
                    "You're checked in to {{eventTitle}}",
                    "<p>Hi {{userName}},</p><p>Your ticket for booking <strong>{{bookingNumber}}</strong> — <strong>{{eventTitle}}</strong> — has been checked in. Enjoy the event!</p>",
                    "You checked in with booking {{bookingNumber}} for {{eventTitle}}.",
                    "userName,bookingNumber,eventTitle",
                    "Sent when a gatekeeper/ticket inspector checks in a customer's ticket."
            );
            seedTemplate(
                    "EVENT_CHAT_MESSAGE",
                    "New message in {{eventTitle}} team chat",
                    "<p>{{senderName}} sent a new message in the team chat for <strong>{{eventTitle}}</strong>.</p><p>Open the event chat to view and reply.</p>",
                    "{{senderName}} sent a new message in {{eventTitle}} team chat.",
                    "eventTitle,senderName",
                    "Sent to an organizer/staff member who is not currently connected to the event chat when a new message arrives."
            );
            log.info("Notification template seeder completed successfully");
        } catch (Exception e) {
            log.error("Notification template seeder failed: {}", e.getMessage(), e);
        }
    }

    private void seedTemplate(String name, String emailSubject, String emailBody,
                               String inAppBody, String variables, String description) {
        if (templateRepository.existsByName(name)) {
            return;
        }
        templateRepository.save(NotificationTemplate.builder()
                .name(name)
                .emailSubject(emailSubject)
                .emailBody(emailBody)
                .inAppBody(inAppBody)
                .variables(variables)
                .description(description)
                .build());
        log.info("Seeded notification template: {}", name);
    }
}
