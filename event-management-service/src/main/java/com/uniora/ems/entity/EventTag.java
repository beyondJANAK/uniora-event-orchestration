package com.uniora.ems.entity;

import com.uniora.shared_library.base.entity.AuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@Entity
@Table(name = "event_tags", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "tag_name"}))
@AllArgsConstructor
@NoArgsConstructor
public class EventTag extends AuditEntity {

    @Id
    @SequenceGenerator(name = "event_tag_seq_gen", sequenceName = "event_tag_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_tag_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "tag_name", nullable = false, length = 50)
    private String tagName;
}
