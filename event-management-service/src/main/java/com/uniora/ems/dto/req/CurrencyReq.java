package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CurrencyReq {
    private Long id;
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    private String symbol;
    private boolean isDefault;
}
