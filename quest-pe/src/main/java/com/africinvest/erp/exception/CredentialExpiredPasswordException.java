package com.africinvest.erp.exception;

import java.io.Serial;
import org.springframework.security.core.AuthenticationException;

public class CredentialExpiredPasswordException
    extends AuthenticationException {

  /**
   *
   */
  @Serial
  private static final long serialVersionUID = 2404609450785339745L;

  public CredentialExpiredPasswordException(String msg) {
    super(msg);
  }

}
