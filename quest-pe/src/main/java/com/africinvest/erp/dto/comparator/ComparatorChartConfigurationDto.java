package com.africinvest.erp.dto.comparator;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComparatorChartConfigurationDto {

  private Long id;

  private List<Double> xValues;

  private List<Double> yValues;

  private String xTitle;

  private String yTitle;

  private List<String> pointNames;

  public ComparatorChartConfigurationDto() {
    this.xValues = new ArrayList<Double>();
    this.yValues = new ArrayList<Double>();
    this.pointNames = new ArrayList<String>();
  }
}
