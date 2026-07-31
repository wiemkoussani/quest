package com.africinvest.erp.exception;

public class InvestmentThresholdExceededException extends RuntimeException {
    public InvestmentThresholdExceededException(String message) {
        super(message);
    }
}
