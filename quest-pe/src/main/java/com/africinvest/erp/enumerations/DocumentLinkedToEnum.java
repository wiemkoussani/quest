package com.africinvest.erp.enumerations;

public enum DocumentLinkedToEnum {
  CONTACT("CONTACT"),
  DEAL("DEAL"),
  COMPANY("COMPANY"),
  FUND("FUND"),
  INVESTOR("INVESTOR"),
  VEHICLE("VEHICLE"),
  ACTIVITY("ACTIVITY"),
  MISSION("MISSION"),
  MISSION_REQUEST("MISSION_REQUEST"),
  WORKFLOW("WORKFLOW"),
  ESG("ESG"),
  CAP_TABLE("CAP_TABLE"),
  GRANT("GRANT"),
  INFRASTRUCTURE_EXPENSES_GRANT("INFRASTRUCTURE_EXPENSES_GRANT"),
  TASK("TASK"),
  MESSAGE("MESSAGE"),
  COMMITEE("COMMITEE"),
  SPV("SPV");

  private final String value;

  DocumentLinkedToEnum(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }
}
