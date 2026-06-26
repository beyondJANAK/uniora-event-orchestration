package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitiatePaymentReq {
    @NotNull
    private String gateway; // ESEWA | KHALTI
}
