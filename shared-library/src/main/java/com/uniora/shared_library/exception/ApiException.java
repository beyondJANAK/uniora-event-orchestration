package com.uniora.shared_library.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.io.Serial;

@Getter
@AllArgsConstructor
public class ApiException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    
    private int responseCode;
    private String message;
    private HttpStatus status;

    public ApiException(String message, HttpStatus status, int responseCode) {
        super(message);
        this.message = message;
        this.status = status;
        this.responseCode = responseCode;
    }

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.message = message;
        this.status = status;
    }
}