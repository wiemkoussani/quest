package com.africinvest.erp.enumerations;

public enum InstrumentTypeEnum {
  ACTION, INVEST_VEHICLE_ACTION, OBLIGATION, LOAN, BOND, GRANT, OFF_BALANCE_SHEET;

  public static InstrumentTypeEnum fromString(String value) {
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalArgumentException("Input string cannot be null or empty");
    }
    try {
      return InstrumentTypeEnum.valueOf(value);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid InstrumentTypeEnum: " + value);
    }
  }
}
