package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialChartsDefinitionDto {

  private String chartType;
  private List<FinancialDashboardMetricDto> metrics;

  public FinancialChartsDefinitionDto() {
    this.metrics = new ArrayList<>();
  }
}
