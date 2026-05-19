package com.uniora.shared_library.base.controller;

import com.uniora.shared_library.config.CustomMessageSource;
import com.uniora.shared_library.dto.res.GlobalApiRes;
import com.uniora.shared_library.enums.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public class BaseController {
    private final CustomMessageSource messageSource;

    protected <T> GlobalApiRes<T> successResponse(T data, Message message, Object... args) {
        return GlobalApiRes.<T>builder()
                .success(true)
                .responseCode(String.valueOf(HttpStatus.OK.value()))
                .message(messageSource.get(message.getCode(), args))
                .data(data)
                .build();
    }

    protected <T> GlobalApiRes<T> errorResponse(String errorMessage, HttpStatus status) {
        return GlobalApiRes.<T>builder()
                .success(false)
                .responseCode(String.valueOf(status.value()))
                .message(errorMessage)
                .build();
    }
}
