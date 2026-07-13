package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventFaqReq {
    private Long id;
    @NotBlank
    private String question;
    @NotBlank
    private String answer;
    private Integer displayOrder;
}
