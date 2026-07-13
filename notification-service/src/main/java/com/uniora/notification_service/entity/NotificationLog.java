package com.uniora.notification_service.entity;

import com.uniora.notification_service.enums.NotificationStatus;
import com.uniora.shared_library.base.entity.AuditActiveEntity;
import com.uniora.shared_library.enums.notification.NotificationChannel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "notification_log")
@AllArgsConstructor
@NoArgsConstructor
public class NotificationLog extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "notif_log_seq_gen", sequenceName = "notif_log_seq", allocationSize = 1)
    @GeneratedValue(generator = "notif_log_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    // Null when the recipient has no auth-service account (e.g. event staff invited by email only).
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "recipient_email")
    private String recipientEmail;

    // Null for ad-hoc/custom-message sends that aren't based on a stored template.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = true)
    private NotificationTemplate template;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationChannel type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private NotificationStatus status;

    @Column(name = "subject")
    private String subject;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
}
