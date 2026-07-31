package com.africinvest.erp.dto;

import com.africinvest.erp.enumerations.MetricAggregationGroupByEnum;
import com.africinvest.erp.enumerations.MetricAggregationOperatorEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricAggregationRequest {

  private SelectedCompany selectedCompany;

  private SelectedPeriodMetric selectedPeriodMetric;

  private MetricAggregationOperatorEnum operator;

  private MetricAggregationGroupByEnum groupBy;
}
