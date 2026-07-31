package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CompanyNameNotFoundException extends BaseException {
    public CompanyNameNotFoundException(String message) {
        super(message);
    }
}
