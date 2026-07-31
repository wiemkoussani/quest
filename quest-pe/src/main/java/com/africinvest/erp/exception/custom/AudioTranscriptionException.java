package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class AudioTranscriptionException extends BaseException {

    public AudioTranscriptionException(String message) {
        super(message);
    }
    public AudioTranscriptionException(String message, Throwable cause) {
        super(message,cause);
    }
}
