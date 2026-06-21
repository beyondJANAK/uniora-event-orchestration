package com.uniora.ems.dto.req;

import com.uniora.ems.enums.ImageType;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventImageItemReq {
    @NotNull
    private Long storedObjectId;
    @ValidEnum(enumClass = ImageType.class)
    private String imageType;
    private Integer displayOrder;
    private String caption;
}
