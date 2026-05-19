package com.uniora.shared_library.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Message {
    SUCCESS("request.success"),
    INVALID("request.invalid"),
    INTERNAL_SERVER_ERROR("internal.server.error"),
    UNAUTHORIZED("request.unauthorized"),
    RESOURCE_ALREADY_EXISTS("resource.already.exists"),
    NOT_FOUND("not.found"),
    REQUEST_FAILED("request.failed"),
    ACCESS_DENIED("access.denied"),
    NOT_ALLOWED("not.allowed"),
    REQUIRED("required"),
    UNIQUE_VIOLATION("violation.unique"),
    FOREIGN_KEY_VIOLATION("violation.fk"),
    NOT_NULL_VIOLATION("violation.not.null"),
    LENGTH_VIOLATION("violation.length"),
    RANGE_VIOLATION("violation.range"),
    DATA_FORMAT_VIOLATION("violation.data.format"),
    DATE_TIME_FORMAT_VIOLATION("violation.date.format"),
    CONSTRAINT_VIOLATION("violation.constraint"),
    DATA_EXCEPTION("data.exception"),
    PROPERTY_EXCEPTION("property.value.exception"),
    EXPIRED("expired"),
    DUPLICATE_CHECK("duplicate.check"),
    DUPLICATION_FOUND("duplicate.found"),
    DUPLICATION_NOT_FOUND("duplicate.not.found"),
    ALREADY_EXISTS("already.exists"),

    FAIL("response.failed"),
    OUT_OF_STOCK("out.of.stock"),
    MULTIPLE_RENT("multiple.rent.not.allowed"),
    BUSINESS_WON_LOSS_BOTH_TRUE("business.won.loss.both.true"),
    METHOD_INVALID("method.invalid"),
    NOT_FOUND_EXCEPTION("exception.not.found"),
    EXCEPTION("exception.thrown"),
    DOWNLOADED("download.success"),
    DELETED("deleted"),
    EXPORT_EXCEL_SUCCESS("data.exported"),
    SAVE("saved.success"),
    UPDATE("update.success"),
    INVALID_CREDENTIALS("invalid.credentials"),
    AUTHENTICATION_ERROR("authentication.error"),
    MAIL_SENT("mail.sent"),
    RETURN_MAIL_SENT("remainder.mail.sent");
    final String code;
}
