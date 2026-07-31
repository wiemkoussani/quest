package com.africinvest.erp.exception.custom;

import jakarta.ws.rs.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class RequiredFieldMissingException extends BaseException {
    public RequiredFieldMissingException(String message) {
        super(message);
    }
}
