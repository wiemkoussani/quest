package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.deliverables.MetricRuleDto;
import com.africinvest.erp.dto.deliverables.MetricsRuleParametersDto;
import com.africinvest.erp.dto.deliverables.TemplatePeriodsTemplatesVisibility;

import java.util.List;

public interface IMetricsRulesService {

  MetricRuleDto saveMetricRule(MetricRuleDto dto);

  List<MetricRuleDto> getAllMetricRule();

  void deleteMetricRule(Long ruleId);

  TemplatePeriodsTemplatesVisibility getAllMetricRulesByCompany(Long companyId, String category);

  public MetricsRuleParametersDto getRuleConfigurationParameters();


}
