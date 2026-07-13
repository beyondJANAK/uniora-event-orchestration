package com.uniora.ems.dto.req;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AddEventImagesReq {
    @NotEmpty
    @Valid
    private List<EventImageItemReq> images;
}
