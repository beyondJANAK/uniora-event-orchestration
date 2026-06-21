package com.uniora.ems.entity;

import com.uniora.ems.enums.ImageType;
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

@Getter
@Setter
@Builder
@Entity
@Table(name = "event_images")
@AllArgsConstructor
@NoArgsConstructor
public class EventImage extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "event_image_seq_gen", sequenceName = "event_image_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_image_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "stored_object_id", nullable = false)
    private Long storedObjectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "image_type", nullable = false, length = 20)
    private ImageType imageType;

    @Column(name = "display_order")
    private int displayOrder;

    @Column(length = 255)
    private String caption;
}
