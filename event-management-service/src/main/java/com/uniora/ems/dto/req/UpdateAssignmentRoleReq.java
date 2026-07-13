package com.uniora.ems.dto.req;

import com.uniora.ems.enums.EventRole;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAssignmentRoleReq {
    @ValidEnum(enumClass = EventRole.class)
    private String eventRole;
    private String assignmentNote;
}
