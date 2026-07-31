package com.africinvest.erp.domain.questConfig;

public enum CalculationMode {
  CALCULATION_BASED_ON_NOTICES("CALCULATION_BASED_ON_NOTICES"),
  CALCULATION_BASED_ON_INVESTOR_CASHFLOWS("CALCULATION_BASED_ON_INVESTOR_CASHFLOWS"),
  GICS_SECTOR("GICS_SECTOR"),
  PRIMARY_SECONDARY_SECTOR("PRIMARY_SECONDARY_SECTOR"),
  SHAREHOLDING("SHAREHOLDING"),
  CAP_TABLES("CAP_TABLES"),
  IANDP("IANDP"),
  MCP("MCP"),
  REDMED("REDMED"),
  LIMITED_DATA("LIMITED_DATA"),
  DEFAULT("DEFAULT"),
  YES("YES"),
  NO("NO");;

  public final String calculationMode;

  CalculationMode(String calculationMode) {
    this.calculationMode = calculationMode;
  }

  public static CalculationMode get(String calculationMode) {
    for (CalculationMode e : values()) {
      if (e.calculationMode.equals(calculationMode)) {
        return e;
      }
    }
    return null;
  }
}
