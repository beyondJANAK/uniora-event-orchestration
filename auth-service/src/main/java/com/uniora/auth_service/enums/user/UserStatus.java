package com.uniora.auth_service.enums.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public enum UserStatus {
    ACTIVE(1), INACTIVE(0), DELETED(-1), PENDING_ACTIVATION(2);
    private final int code;

    public static UserStatus fromCode(int code) {
        for (UserStatus s : values()) { if (s.code == code) return s; }
        throw new IllegalArgumentException("Unknown status code: " + code);
    }
}
