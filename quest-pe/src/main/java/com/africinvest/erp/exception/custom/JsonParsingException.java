package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class JsonParsingException extends BaseException {
    public JsonParsingException(String message, Throwable cause) {
        super(message);
    }

}
