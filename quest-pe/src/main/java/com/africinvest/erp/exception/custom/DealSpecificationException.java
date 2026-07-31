package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class DealSpecificationException extends BaseException {
    public DealSpecificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
