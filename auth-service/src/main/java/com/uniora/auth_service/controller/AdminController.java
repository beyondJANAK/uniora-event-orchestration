package com.uniora.auth_service.controller;

import com.uniora.auth_service.constants.ApiConstants;
import com.uniora.auth_service.dto.req.ChangeRoleReq;
import com.uniora.auth_service.dto.req.CreateUserReq;
import com.uniora.auth_service.dto.req.OrganizersFilterReq;
import com.uniora.auth_service.dto.req.ResetPasswordReq;
import com.uniora.auth_service.dto.req.ToggleOrganizerApprovalReq;
import com.uniora.auth_service.dto.req.UserDropdownFilterReq;
import com.uniora.auth_service.dto.res.OrganizerVerificationRes;
import com.uniora.auth_service.service.AdminUserService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.GlobalApiReq;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Admin.ADMIN_URL)
public class AdminController extends BaseController {
    private final AdminUserService adminUserService;

    @PostMapping(ApiConstants.Admin.USERS)
    public ResponseEntity<GlobalApiRes<?>> getAllUsers(@Valid @RequestBody GlobalApiReq<SearchFilter> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.getAllUsers(req.getData(), urn),
                        Message.SUCCESS, "Users fetched"));
    }

    @PostMapping(ApiConstants.Admin.USERS_DROPDOWN)
    public ResponseEntity<GlobalApiRes<?>> getUsersDropdown(@RequestBody GlobalApiReq<UserDropdownFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.getUsersDropdown(req.getData(), urn),
                        Message.SUCCESS, "Users dropdown"));
    }

    @GetMapping(ApiConstants.Admin.USER_BY_ID)
    public ResponseEntity<GlobalApiRes<?>> getUser(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.getUserById(id, urn),
                        Message.SUCCESS, "User fetched"));
    }

    @PatchMapping(ApiConstants.Admin.CHANGE_ROLE)
    public ResponseEntity<GlobalApiRes<?>> changeRole(@Valid @RequestBody GlobalApiReq<ChangeRoleReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.changeUserRole(req.getData(), urn),
                        Message.UPDATE, "Role"));
    }

    @PatchMapping(ApiConstants.Admin.TOGGLE_STATUS_USER_STATUS)
    public ResponseEntity<GlobalApiRes<?>> toggleStatus(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.toggleUserStatus(id, urn),
                        Message.UPDATE, "Status"));
    }

    @DeleteMapping(ApiConstants.Admin.DELETE_USER)
    public ResponseEntity<GlobalApiRes<?>> deleteUser(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.deleteUser(id, urn),
                        Message.DELETED, "User"));
    }

    @PatchMapping(ApiConstants.Admin.RESET_PASSWORD)
    public ResponseEntity<GlobalApiRes<?>> resetPassword(@Valid @RequestBody GlobalApiReq<ResetPasswordReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.resetPassword(req.getData(), urn),
                        Message.UPDATE, "Password"));
    }

    @PostMapping(ApiConstants.Admin.ORGANIZERS)
    public ResponseEntity<GlobalApiRes<?>> fetchAllOrganizers(@Valid @RequestBody GlobalApiReq<OrganizersFilterReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.fetchAllOrganizers(req.getData(), urn),
                        Message.SUCCESS, "Organizers fetched"));
    }

    @GetMapping(ApiConstants.Admin.ORGANIZER_BY_ID)
    public ResponseEntity<GlobalApiRes<OrganizerVerificationRes>> getVerificationDetails(@PathVariable Long id, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(adminUserService.getOrganizerVerification(id, urn),
                        Message.SUCCESS, "Verification details fetched"));
    }

    @PostMapping(ApiConstants.Admin.TOGGLE_ORGANIZERS_APPROVAL)
    public ResponseEntity<GlobalApiRes<?>> toggleOrganizerApproval(@Valid @RequestBody GlobalApiReq<ToggleOrganizerApprovalReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.toggleOrganizerApproval(req.getData(), urn),
                        Message.UPDATE, "Organizer"));
    }

    @PostMapping(ApiConstants.Admin.CREATE_USER)
    public ResponseEntity<GlobalApiRes<?>> createUser(@Valid @RequestBody GlobalApiReq<CreateUserReq> req, @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(
                        adminUserService.createUser(req.getData(), urn),
                        Message.SAVE, "User"));
    }
}
