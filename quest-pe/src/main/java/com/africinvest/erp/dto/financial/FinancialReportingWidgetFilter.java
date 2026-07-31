package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.deliverables.DatePeriodFilter;
import com.africinvest.erp.dto.deliverables.TemplateMetric;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialReportingWidgetFilter {

  private List<Long> selectedCompanies;
  private DatePeriodFilter datePeriodFilter;
  private List<TemplateMetric> selectedMetrics;

  public FinancialReportingWidgetFilter() {
    this.selectedCompanies = new ArrayList<>();
    this.selectedMetrics = new ArrayList<>();
  }
}
