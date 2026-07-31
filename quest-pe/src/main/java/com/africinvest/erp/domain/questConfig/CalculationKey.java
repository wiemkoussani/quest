package com.africinvest.erp.domain.questConfig;

public enum CalculationKey {
  VALUATION_SIMULATION_MODE("VALUATION_SIMULATION_MODE"),
  SECTORS_MODE("SECTORS_MODE"),
  SHAREHOLDERS_MODE("SHAREHOLDERS_MODE"),
  POSTION_ACTIVE("POSTION_ACTIVE"),
  GRANTS_ACTIVE("GRANTS_ACTIVE"),
  COMPANY_DEAL_HEADERS_MODE("COMPANY_DEAL_HEADERS_MODE"),
  INVESTOR_PORTALS_MODE("INVESTOR_PORTALS_MODE"),
  CHECK_TOTAL_INVESTED_CASHFLOW_EXCEEDANCE("CHECK_TOTAL_INVESTED_CASHFLOW_EXCEEDANCE");


  public final String calculationKey;

  CalculationKey(String calculationKey) {
    this.calculationKey = calculationKey;
  }

  public static CalculationKey get(String calculationKey) {
    for (CalculationKey e : values()) {
      if (e.calculationKey.equals(calculationKey)) {
        return e;
      }
    }
    return null;
  }
}
