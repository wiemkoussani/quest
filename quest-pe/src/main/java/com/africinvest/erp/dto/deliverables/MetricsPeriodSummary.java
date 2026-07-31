package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsPeriodSummary {

  private String identifier;
  private List<MetricData> metrics;

  public MetricsPeriodSummary(String identifier) {
    this.identifier = identifier;
    this.metrics = new ArrayList<>();
  }
}
