package com.africinvest.erp.exception;

import org.springframework.security.core.AuthenticationException;

public class TemporaryAccessNotStartedException extends AuthenticationException {
  public TemporaryAccessNotStartedException(String message) {
    super(message);
  }
}
