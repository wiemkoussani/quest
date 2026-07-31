package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.SubmissionAtPeriodDto;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public interface IMetricValueService {

  @Transactional
  MetricValueDto recalculateFormula(MetricValueDto metricDto);

  void saveMetricUnit(MetricValueDto metricValueDto);

  MetricValueDto updateMetricFormulaValue(MetricValueDto metricDto);

  @Transactional
  Map<String, Long> saveMultipleMetricValue(List<MetricValueDto> metricDtoList, DealMetricInfoDto dealMetricInfoDto);

  Long saveMetricValue(MetricValueDto metricDto, DealMetricInfoDto dealMetricInfoDto);


  void updateFormula(Map<String, List<MetricValueDto>> map);

  @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
  String calculateMetricsWithoutPersist(Long companyId, String category, String template,Long templateInstanceId,
      SubmissionAtPeriodDto submissionAtPeriodDto);

  @SuppressWarnings("Duplicates")
  Map<Long, Map<String, List<MetricValueDto>>> getReviewsExcelLike(Long metricTemplateInstanceId);


  Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues, boolean export);

  List<MetricValueDto> findAllMetricsLabelFromLastInstance(
      Map<String, List<String>> labelTemplateList);
}
