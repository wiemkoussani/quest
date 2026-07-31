package com.africinvest.erp.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsAggregationPeriod {

  private String label;

  private List<MetricsAggregationCell> metrics;

  public MetricsAggregationPeriod() {
    this.metrics = new ArrayList<>();
  }
}
