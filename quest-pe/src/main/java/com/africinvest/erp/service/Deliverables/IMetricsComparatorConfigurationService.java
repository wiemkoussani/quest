package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.comparator.MetricComparatorConfigurationDto;

import java.util.List;

public interface IMetricsComparatorConfigurationService {
  public MetricComparatorConfigurationDto saveComparatorConfiguration(
      MetricComparatorConfigurationDto comparatorConfiguration);

  public List<MetricComparatorConfigurationDto> getConfigurationByMetricCategory(String category);


}
