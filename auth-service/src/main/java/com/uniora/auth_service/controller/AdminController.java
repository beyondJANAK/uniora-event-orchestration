package com.uniora.auth_service.controller;

import com.uniora.auth_service.constants.ApiConstants;
import com.uniora.auth_service.dto.res.UserRes;
import com.uniora.auth_service.service.AdminUserService;
import com.uniora.shared_library.base.controller.BaseController;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping(ApiConstants.Admin.ADMIN_URL)
public class AdminController extends BaseController {
    private final AdminUserService adminUserService;

    @GetMapping(ApiConstants.Admin.USERS)
    public ResponseEntity<GlobalApiRes<List<UserRes>>> getAllUsers(@Valid @RequestBody GlobalApiReq<SearchFilter> req) {
        return ResponseEntity.ok(successResponse(adminUserService.getAllUsers(req.getData()), Message.SUCCESS, "Users fetched"));
    }

    @GetMapping(ApiConstants.Admin.USERS + "/{id}")
    public ResponseEntity<GlobalApiRes<UserRes>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(successResponse(adminUserService.getUserById(id), Message.SUCCESS, "User fetched"));
    }

    @PatchMapping(ApiConstants.Admin.USERS + "/{id}" + ApiConstants.Admin.CHANGE_ROLE)
    public ResponseEntity<GlobalApiRes<String>> changeRole(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        adminUserService.changeUserRole(id, body.get("role"));
        return ResponseEntity.ok(successResponse("Role updated", Message.UPDATE, "Role"));
    }

    @PatchMapping(ApiConstants.Admin.USERS + "/{id}" + ApiConstants.Admin.TOGGLE_STATUS)
    public ResponseEntity<GlobalApiRes<String>> toggleStatus(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        adminUserService.toggleUserStatus(id, body.get("enabled"));
        return ResponseEntity.ok(successResponse("Status updated", Message.UPDATE, "Status"));
    }

    @DeleteMapping(ApiConstants.Admin.USERS + "/{id}")
    public ResponseEntity<GlobalApiRes<String>> deleteUser(@PathVariable Long id) {
        adminUserService.deleteUser(id);
        return ResponseEntity.ok(successResponse("User deleted", Message.DELETED, "User"));
    }

    @PatchMapping(ApiConstants.Admin.USERS + "/{id}" + ApiConstants.Admin.RESET_PASSWORD)
    public ResponseEntity<GlobalApiRes<String>> resetPassword(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        adminUserService.resetPassword(id, body.get("password"));
        return ResponseEntity.ok(successResponse("Password reset", Message.UPDATE, "Password"));
    }
}
