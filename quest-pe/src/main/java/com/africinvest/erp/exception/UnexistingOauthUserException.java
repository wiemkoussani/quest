package com.africinvest.erp.exception;

import org.springframework.security.core.AuthenticationException;

public class UnexistingOauthUserException extends AuthenticationException {

  public UnexistingOauthUserException(String message) {
    super(message);
  }
}
