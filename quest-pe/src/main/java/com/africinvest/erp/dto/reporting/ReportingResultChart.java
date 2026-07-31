package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.dto.comparator.Xaxe;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingResultChart {

  private String legend;
  private List<Xaxe> xAxeList;
  private String chartType;

  public ReportingResultChart() {
    this.xAxeList = new ArrayList<>();
  }
}
