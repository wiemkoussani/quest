package com.africinvest.erp.exception;

public class ShareholderImportException extends Exception {

  public ShareholderImportException() {
  }

  public ShareholderImportException(String message) {
    super(message);
  }

  public String generateDescription() {
    return this.getMessage();
  }
}
