package com.uniora.ems.entity;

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
@Table(name = "master_seat_types")
@AllArgsConstructor
@NoArgsConstructor
public class SeatType extends MasterDataEntity {

    @Id
    @SequenceGenerator(name = "seat_type_seq_gen", sequenceName = "seat_type_seq", allocationSize = 1)
    @GeneratedValue(generator = "seat_type_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;
}
