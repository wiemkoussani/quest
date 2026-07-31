package com.africinvest.erp.exception.custom;

public class ConversationNotFoundException extends BaseException{

  public ConversationNotFoundException(String message) {
    super(message);
  }

  public ConversationNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
