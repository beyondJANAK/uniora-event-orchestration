package com.uniora.ems.entity;

import com.uniora.shared_library.base.entity.AuditActiveEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class MasterDataEntity extends AuditActiveEntity {

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "display_order")
    private int displayOrder;
}
