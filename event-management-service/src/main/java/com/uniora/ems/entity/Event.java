package com.uniora.ems.entity;

import com.uniora.ems.enums.EventStatus;
import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "events")
@AllArgsConstructor
@NoArgsConstructor
public class Event extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_seq_gen", sequenceName = "event_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "event_type_id", nullable = false)
    private Long eventTypeId;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "venue_id")
    private Long venueId;

    @Column(name = "organizer_id", nullable = false)
    private Long organizerId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(length = 50)
    private String timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(name = "total_booked")
    private int totalBooked;

    @Column(name = "total_checked_in")
    private int totalCheckedIn;

    @Column(name = "cover_image_id")
    private Long coverImageId;

    @Column(name = "is_featured")
    private boolean isFeatured;

    @Column(name = "is_free")
    private boolean isFree;

    @Column(name = "is_public")
    private boolean isPublic;

    @Column(name = "registration_opens_at")
    private LocalDateTime registrationOpensAt;

    @Column(name = "registration_closes_at")
    private LocalDateTime registrationClosesAt;

    @Column(name = "cancellation_policy", columnDefinition = "TEXT")
    private String cancellationPolicy;

    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "currency_id")
    private Long currencyId;

    @Column(name = "cancellation_reason", length = 1000)
    private String cancellationReason;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "alert_50_sent", nullable = false)
    private boolean alert50Sent = false;

    @Column(name = "alert_80_sent", nullable = false)
    private boolean alert80Sent = false;
}
