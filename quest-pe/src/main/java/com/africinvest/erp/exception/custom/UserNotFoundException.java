package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UserNotFoundException extends BaseException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
