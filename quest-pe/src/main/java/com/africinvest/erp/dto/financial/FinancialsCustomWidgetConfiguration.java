package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.commons.ChartConfig;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialsCustomWidgetConfiguration {

  private List<ChartConfig> chartsDefinition;
  private FinancialReportingWidgetFilter filter;

  public FinancialsCustomWidgetConfiguration() {
    this.chartsDefinition = new ArrayList<>();
  }

}
