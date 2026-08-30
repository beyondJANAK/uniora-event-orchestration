package com.uniora.auth_service.controller;

import com.uniora.auth_service.dto.res.UserInternalRes;
import com.uniora.auth_service.service.InternalUserService;
import com.uniora.shared_library.base.controller.BaseController;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/internal")
public class InternalController extends BaseController {

    private final InternalUserService internalUserService;

    @GetMapping("/users/{id}")
    public ResponseEntity<GlobalApiRes<UserInternalRes>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(
                successResponse(
                        internalUserService.getUserById(id),
                        Message.SUCCESS, "User"));
    }

    @GetMapping("/users/{id}/activation-link")
    public ResponseEntity<GlobalApiRes<String>> getActivationLink(@PathVariable Long id, @RequestParam String kind) {
        return ResponseEntity.ok(
                successResponse(
                        internalUserService.generateActivationLink(id, kind),
                        Message.SUCCESS, "Link"));
    }

    @GetMapping("/users")
    public ResponseEntity<GlobalApiRes<List<UserInternalRes>>> listUsersByType(@RequestParam String userType) {
        return ResponseEntity.ok(
                successResponse(
                        internalUserService.listByType(userType),
                        Message.SUCCESS, "Users"));
    }

    @GetMapping("/users/search")
    public ResponseEntity<GlobalApiRes<UserInternalRes>> searchUser(@RequestParam String query) {
        return ResponseEntity.ok(
                successResponse(
                        internalUserService.searchByEmailOrPhone(query),
                        Message.SUCCESS, "User"));
    }
}
