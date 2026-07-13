package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MasterDataReq {
    private Long id;
    @NotBlank
    private String name;
    private String description;
    private String iconName;
    private String colorCode;
    private Integer displayOrder;
}
