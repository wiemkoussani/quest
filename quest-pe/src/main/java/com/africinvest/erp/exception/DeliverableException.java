package com.africinvest.erp.exception;

/**
 * @Subclass: DeliverableTokenIdentifierIsUndefinedException
 * @Subclass: DeliverableIncorrectMetricValueException
 * @Subclass: DeliverableTemplateNotFoundException
 * @Subclass: DeliverableCategoryIsInvalidException *
 */
public class DeliverableException extends Exception {

  public DeliverableException() {
    super();
  }

  public DeliverableException(String message) {
    super(message);
  }

  public String generateDescription() {
    return this.getMessage();
  }
}
