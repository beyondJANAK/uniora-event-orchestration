package com.uniora.ems.dto.req;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReorderImagesReq {
    @NotEmpty
    private List<Long> imageIds;
}
