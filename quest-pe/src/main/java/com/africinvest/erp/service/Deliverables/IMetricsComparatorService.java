package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.company.CompanyMetricsDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;

import java.util.List;

public interface IMetricsComparatorService {

  public List<CompanyMetricsDto> getCompanyMetrics(String category, FinancialAnalysis filter);

  public List<MetricTemplateInstanceDto> getMetricTemplateInstance(Long companyId,
                                                                   String periodIdentifier);


}
