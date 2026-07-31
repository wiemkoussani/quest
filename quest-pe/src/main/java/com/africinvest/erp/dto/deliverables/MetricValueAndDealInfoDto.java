package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricValueAndDealInfoDto {

  MetricValueDto metricValue;

  DealMetricInfoDto dealMetricInfo;
}
