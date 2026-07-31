package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AiDocumentProcessingException extends BaseException {
    public AiDocumentProcessingException(String message) {
        super(message);
    }
    public AiDocumentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
