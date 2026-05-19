package com.uniora.shared_library.exception;

import org.springframework.http.HttpStatus;

public class TypeMismatch extends AppException {
    final String message;

    @Override
    public String toString() {
        return message;
    }

    public TypeMismatch(String message) {
        super(message, HttpStatus.BAD_REQUEST);
        this.message = message;
    }
}
