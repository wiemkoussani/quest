package com.africinvest.erp.enumerations;

public enum DealStatusEnum {

  IDENTIFIED("Identified"), SCREENING_COMMITTEE("Screening Committee"), TERM_SHEET("Term Sheet"),
  DUE_DILIGENCE("Due Diligence"), SIGNING("Signing"), IN_PORTFOLIO("In Portfolio"), EXITED(
      "Exited"),
  ON_HOLD("On Hold"), DEAD("Dead"), PIPELINE("Pipeline");
  private String status;

  DealStatusEnum(String status) {
    this.status = status;
  }

  public String toString() {
    return this.status;
  }
}
