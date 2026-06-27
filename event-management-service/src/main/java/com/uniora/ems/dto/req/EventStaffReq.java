package com.uniora.ems.dto.req;

import com.uniora.ems.enums.EventRole;
import com.uniora.shared_library.utils.annotation.ValidEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventStaffReq {
    @NotBlank
    @Email
    private String email;
    private String phone;
    @NotBlank
    private String fullName;
    @ValidEnum(enumClass = EventRole.class)
    private String eventRole;
    private String assignmentNote;
    private boolean canScanTickets;
}
