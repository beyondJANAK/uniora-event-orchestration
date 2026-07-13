package com.uniora.ems.entity;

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
@Table(name = "master_event_categories")
@AllArgsConstructor
@NoArgsConstructor
public class EventCategory extends MasterDataEntity {

    @Id
    @SequenceGenerator(name = "event_category_seq_gen", sequenceName = "event_category_seq", allocationSize = 1)
    @GeneratedValue(generator = "event_category_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "icon_name", length = 50)
    private String iconName;
}
