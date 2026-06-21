package com.uniora.ems.dto.req;

import com.uniora.ems.enums.EventStatus;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForceStatusChangeReq {
    @ValidEnum(enumClass = EventStatus.class)
    private String status;
    @NotBlank
    private String reason;
}
