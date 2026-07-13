package com.uniora.ems.dto.req;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitFeedbackReq {
    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    private String comment;
}
