package com.uniora.notification_service.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Year;

@Slf4j
@Service
@RefreshScope
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:no-reply@uniora.com}")
    private String fromEmail;

    @Value("${spring.mail.from-name:Uniora}")
    private String fromName;

    public void sendEmail(String toEmail, String subject, String bodyHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            // RELATED mode (not MIXED) is required for an inline cid: image to be rendered
            // as part of the HTML body instead of showing up as a separate attachment.
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_RELATED, "UTF-8");
            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(buildEmailHtml(bodyHtml), true);
            helper.addInline("unioraLogo", new ClassPathResource("templates/logo.png"));
            mailSender.send(message);
        } catch (MessagingException | IOException e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Email delivery failed: " + e.getMessage(), e);
        }
    }

    public String buildEmailHtml(String bodyContent) throws IOException {
        ClassPathResource resource = new ClassPathResource("templates/email-base.html");
        String baseTemplate = resource.getContentAsString(StandardCharsets.UTF_8);
        return baseTemplate
                .replace("{{BODY_CONTENT}}", bodyContent)
                .replace("{{YEAR}}", String.valueOf(Year.now().getValue()));
    }
}
