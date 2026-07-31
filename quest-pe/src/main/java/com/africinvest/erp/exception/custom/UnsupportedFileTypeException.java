package com.africinvest.erp.exception.custom;

public class UnsupportedFileTypeException extends BaseException{
    public UnsupportedFileTypeException(String message) {
        super(message);
    }
    public UnsupportedFileTypeException(String message, Throwable cause) {
        super(message, cause);
    }
}
