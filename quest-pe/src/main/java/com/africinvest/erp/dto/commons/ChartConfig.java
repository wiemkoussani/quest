package com.africinvest.erp.dto.commons;

import com.africinvest.erp.enumerations.CustomWidgetChartTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChartConfig {

  private List<ChartSubject> metrics;

  private CustomWidgetChartTypeEnum chartType;

  private String legend;

  public ChartConfig() {
    this.metrics = new ArrayList<>();
  }
}
