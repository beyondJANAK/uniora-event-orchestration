package com.uniora.notification_service.entity;

import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@Entity
@Table(name = "notification_template")
@AllArgsConstructor
@NoArgsConstructor
public class NotificationTemplate extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "notif_template_seq_gen", sequenceName = "notif_template_seq", allocationSize = 1)
    @GeneratedValue(generator = "notif_template_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Column(name = "email_subject")
    private String emailSubject;

    @Column(name = "email_body", columnDefinition = "TEXT")
    private String emailBody;

    @Column(name = "in_app_body", columnDefinition = "TEXT")
    private String inAppBody;

    @Column(name = "variables")
    private String variables;

    @Column(name = "description")
    private String description;
}
