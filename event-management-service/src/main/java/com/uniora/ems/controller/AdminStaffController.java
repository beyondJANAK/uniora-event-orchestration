package com.uniora.ems.controller;

import com.uniora.ems.constants.ApiConstants;
import com.uniora.ems.service.AdminStaffService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class AdminStaffController extends BaseController {

    private final AdminStaffService adminStaffService;

    @PostMapping(ApiConstants.AdminStaff.ADMIN_STAFF_URL)
    public ResponseEntity<GlobalApiRes<?>> listStaff(
            @Valid @RequestBody GlobalApiReq<SearchFilter> req,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminStaffService.listStaff(req.getData(), urn), Message.SUCCESS, "Staff list fetched"));
    }

    @GetMapping(ApiConstants.AdminStaff.ADMIN_STAFF_URL + ApiConstants.AdminStaff.BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getStaff(
            @PathVariable Long id,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(adminStaffService.getStaff(id, urn), Message.SUCCESS, "Staff detail fetched"));
    }
}
