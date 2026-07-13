package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.OrganizerDashboardService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class OrganizerDashboardController extends BaseController {

    private final OrganizerDashboardService organizerDashboardService;

    @GetMapping(ApiConstants.OrganizerDashboard.ORGANIZER_DASHBOARD_URL)
    public ResponseEntity<GlobalApiRes<?>> getDashboard(@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(organizerDashboardService.getDashboard(urn), Message.SUCCESS, "Dashboard data fetched"));
    }
}
