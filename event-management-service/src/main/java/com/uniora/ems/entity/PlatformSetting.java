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

import java.math.BigDecimal;

// Single-row table - PlatformSettingService always reads/creates id=1 (see getOrCreate()).
@Getter
@Setter
@Builder
@Entity
@Table(name = "platform_settings")
@AllArgsConstructor
@NoArgsConstructor
public class PlatformSetting extends AuditActiveEntity {

    @Id
    @SequenceGenerator(name = "platform_setting_seq_gen", sequenceName = "platform_setting_seq", allocationSize = 1)
    @GeneratedValue(generator = "platform_setting_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "commission_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercentage;
}
