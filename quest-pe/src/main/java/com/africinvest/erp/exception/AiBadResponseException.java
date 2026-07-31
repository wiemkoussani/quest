package com.africinvest.erp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class AiBadResponseException extends RuntimeException {
    public AiBadResponseException(String message) {
        super(message);
    }
}
