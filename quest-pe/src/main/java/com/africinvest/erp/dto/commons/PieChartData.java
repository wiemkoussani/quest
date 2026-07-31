package com.africinvest.erp.dto.commons;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PieChartData {

  String label;
  double volume;

  public PieChartData() {
  }

  public PieChartData(String label) {
    this.label = label;
    this.volume = 0;
  }

  public PieChartData(String label, double volume) {
    this.label = label;
    this.volume = volume;
  }

  public void addVolume(double value) {
    this.volume += value;
  }
}
