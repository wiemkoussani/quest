package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AiBadResponseException extends BaseException {
    public AiBadResponseException(String message) {
        super(message);
    }
    public AiBadResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
