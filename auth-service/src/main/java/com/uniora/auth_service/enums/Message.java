package com.uniora.auth_service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Message {
    SUCCESS("request.success"),
    INVALID("request.invalid"),
    INTERNAL_SERVER_ERROR("internal.server.error"),
    UNAUTHORIZED("request.unauthorized"),
    NOT_FOUND("not.found"),
    REQUEST_FAILED("request.failed"),
    ACCESS_DENIED("access.denied"),
    REQUIRED("required"),
    EXPIRED("expired"),
    SAVE("saved.success"),
    UPDATE("update.success"),
    DELETED("deleted"),
    RESOURCE_ALREADY_EXISTS("resource.already.exists");
    final String code;
}
