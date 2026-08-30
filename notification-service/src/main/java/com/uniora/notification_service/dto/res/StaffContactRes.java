package com.uniora.notification_service.dto.res;

import lombok.Getter;
import lombok.Setter;

// Deserializes event-management-service's EventStaffRes - only the fields needed to
// email a staff member are declared; Jackson ignores the rest.
@Getter
@Setter
public class StaffContactRes {
    private String fullName;
    private String email;
}
