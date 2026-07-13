package com.uniora.ems.entity;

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
@Table(name = "event_faqs")
@AllArgsConstructor
@NoArgsConstructor
public class EventFaq extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_faq_seq_gen", sequenceName = "event_faq_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_faq_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Column(name = "display_order")
    private int displayOrder;
}
