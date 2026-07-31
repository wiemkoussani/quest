package com.africinvest.erp.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelectedPeriodMetric {

  private List<String> selectedPeriods;

  private List<MetricInfo> selectedMetrics;

  public SelectedPeriodMetric() {
    this.selectedMetrics = new ArrayList<>();
    this.selectedPeriods = new ArrayList<>();
  }
}
