package com.africinvest.erp.enumerations;

public enum MainPageTypeEnum {
  WORKFLOW_REPORTING("workflowReporting"), DASHBOARD_REPORTING("dashboardReporting");
  public final String label;

  MainPageTypeEnum(String label) {
    this.label = label;
  }
}
