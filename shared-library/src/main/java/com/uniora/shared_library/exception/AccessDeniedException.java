package com.uniora.shared_library.exception;

import com.uniora.shared_library.enums.Message;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class AccessDeniedException extends AppException{
    public AccessDeniedException(Message message, String source, Object... args) {
        super(message,HttpStatus.FORBIDDEN,source,args);
    }

    public AccessDeniedException(Message message, Object... args) {
        super(message,HttpStatus.FORBIDDEN,args);
    }

    public AccessDeniedException(String rawMessage, String source) {
        super(rawMessage,HttpStatus.FORBIDDEN,source);
    }

    public AccessDeniedException(String rawMessage) {
        super(rawMessage,HttpStatus.FORBIDDEN);
    }

    public AccessDeniedException(Object... args) {
        super(Message.ACCESS_DENIED,HttpStatus.FORBIDDEN,args);
    }

    public AccessDeniedException() {
        super(Message.ACCESS_DENIED,HttpStatus.FORBIDDEN);
    }
}
