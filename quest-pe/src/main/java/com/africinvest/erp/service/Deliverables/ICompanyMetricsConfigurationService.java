package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.deliverables.MetricConfigurationDto;
import com.africinvest.erp.dto.deliverables.MetricIdentifierDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceDto;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ICompanyMetricsConfigurationService {

  void saveCompanyMetricConfiguration(Long companyId, MetricConfigurationDto configuration);

  MetricConfigurationDto getCompanyMetricConfiguration(Long companyId, String category);


  MetricConfigurationDto getCompanyEntryMetricConfiguration(Long companyId);

  void saveCompanyEntryMetricConfiguration(Long companyId, MetricConfigurationDto configuration);

  List<MetricTemplateInstanceDto> saveMetricConfigurationIdentifiersSet(Long companyId,
      String category,
      List<MetricIdentifierDto> dto);

  @Transactional
  void saveMetricConfigurationIdentifiers(Long companyId, String category, List<String> identifiers);

}
