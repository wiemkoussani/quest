package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class JsonExtractionException extends BaseException {
    public JsonExtractionException(String message) {
        super(message);
    }
}
