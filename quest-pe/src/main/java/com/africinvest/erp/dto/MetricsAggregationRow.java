package com.africinvest.erp.dto;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsAggregationRow {

  private MetricsAggregationCell hAggregation;

  private List<MetricsAggregationPeriod> periods;

  private String label;
}
