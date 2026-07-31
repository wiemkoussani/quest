package com.africinvest.erp.exception.custom;

public class FileConversionException extends BaseException {
    public FileConversionException(String message) {
        super(message);
    }
    public FileConversionException(String message, Throwable cause) {
      super(message, cause);
    }
}
