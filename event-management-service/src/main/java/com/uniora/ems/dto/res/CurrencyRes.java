package com.uniora.ems.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyRes {
    private Long id;
    private String code;
    private String name;
    private String symbol;
    private boolean isDefault;
    private boolean isActive;
}
