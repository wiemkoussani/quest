package com.africinvest.erp.exception;

import org.springframework.security.core.AuthenticationException;

public class TemporaryAccessExpiredException extends AuthenticationException {
  public TemporaryAccessExpiredException(String message) {
    super(message);
  }
}
