package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class JsonConversionException extends BaseException {

  public JsonConversionException(String message) {
    super(message);
  }
  public JsonConversionException(String message, Throwable cause) {
    super(message, cause);
  }
}
