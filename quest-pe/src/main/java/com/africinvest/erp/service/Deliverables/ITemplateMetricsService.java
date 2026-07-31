package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.SpecificMetricDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.MetricsSchemaInjection;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface ITemplateMetricsService {

  Map<String, List<MetricValueDto>> getAllTemplatesMetrics();

  List<MetricValueDto> addMetricToTemplateFromExcelLike(MetricsSchemaInjection request);


  @Transactional
  void deleteSpecificMetric(SpecificMetricDto specificMetricDto);


  List<MetricValueDto> getDecimalMetricsByTemplate(Long templateInstanceId);

  void removeTemplate(Long templateId);
}
