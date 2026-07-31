package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricValuesAndDealInfoDto {

  List<MetricValueDto> metricValues;

  DealMetricInfoDto dealMetricInfo;
}
