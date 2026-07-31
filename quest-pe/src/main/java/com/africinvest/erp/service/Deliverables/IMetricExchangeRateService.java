package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.MetricForexRateInfoDto;
import java.time.LocalDate;
import java.util.List;


public interface IMetricExchangeRateService {

  MetricForexRateInfoDto getForexRateInfoForInstance(DealMetricInfoDto dealMetricInfo, Period instancePeriod, boolean isLcToFc);

  LocalDate getForexRateByIdentifier(DealMetricInfoDto dealMetricInfo, Period instancePeriod, boolean isLcToFc);

  String getConvertedMetricValue(String value, String originalValue, Long metricTemplateInstanceId, String identifier,
      DealMetricInfoDto dealMetricInfo, boolean withUnit);

  MetricForexRateInfoDto getForexRateInfo(DealMetricInfoDto dealMetricInfo, Period period, boolean isFcToLC);

  String getMetricValueAfterForexConversion(String value, MetricForexRateInfoDto forexRateInfo);

  List<String> checkForexRateInfoValidityForMetricTemplateInstances(List<Period> spreadsheetIdentifiers, DealMetricInfoDto dealMetricInfo);

  String getMetricsCurrency(DealMetricInfoDto dealMetricInfo);
}
