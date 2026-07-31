package com.africinvest.erp.enumerations;

public enum MailReceiverType {
    AI_USER("AI_USER"),
    INVESTOR_PORTAL("INVESTOR_PORTAL"),
    COMPANY_PORTAL("COMPANY_PORTAL"),
    CONTACT("CONTACT");

    private String value;
    MailReceiverType(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }
    }