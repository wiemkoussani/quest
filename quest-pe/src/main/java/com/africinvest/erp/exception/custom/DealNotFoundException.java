package com.africinvest.erp.exception.custom;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DealNotFoundException extends BaseException {


  public DealNotFoundException(String message) {
    super(message);
  }

  public DealNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }

  public DealNotFoundException() {
    super();
  }
}
