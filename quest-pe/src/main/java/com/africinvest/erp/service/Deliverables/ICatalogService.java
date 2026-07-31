package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.MetricDefinition;
import com.africinvest.erp.dto.deliverables.*;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ICatalogService {

  @Transactional
  List<MetricSectionDto> getfiltredCatalog(String filterWord);

  List<MetricSectionDto> getCatalog();

  List<MetricSectionDto> saveCatalog(CatalogConfigurationDto catalog);

  MetricParametersDto getMetricParameters();

  List<MetricDefinition> getMetricDefinition(Long id);

  @Transactional
  MetricExcelLikeRow addCompanySpecificMetric(Long companyId, MetricDto metricDto);
}
