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

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@Builder
@Entity
@Table(name = "event_schedule")
@AllArgsConstructor
@NoArgsConstructor
public class EventSchedule extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_schedule_seq_gen", sequenceName = "event_schedule_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_schedule_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "location_detail")
    private String locationDetail;

    @Column(name = "speaker_name")
    private String speakerName;

    @Column(name = "speaker_title")
    private String speakerTitle;

    @Column(name = "speaker_image_id")
    private Long speakerImageId;

    @Column(name = "display_order")
    private int displayOrder;
}
