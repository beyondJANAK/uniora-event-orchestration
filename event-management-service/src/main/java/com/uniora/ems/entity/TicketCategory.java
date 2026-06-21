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
@Table(name = "master_ticket_categories")
@AllArgsConstructor
@NoArgsConstructor
public class TicketCategory extends MasterDataEntity {

    @Id
    @SequenceGenerator(name = "ticket_category_seq_gen", sequenceName = "ticket_category_seq", allocationSize = 1)
    @GeneratedValue(generator = "ticket_category_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "color_code", length = 7)
    private String colorCode;
}
