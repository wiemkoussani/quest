package com.africinvest.erp.domain.dashboard;

import com.africinvest.erp.enumerations.CustomWidgetChartTypeEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class FinancialChartsDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CustomWidgetChartTypeEnum chartType;

  @OneToMany
  private List<FinancialDashboardMetric> metrics;

  public FinancialChartsDefinition() {
    this.metrics = new ArrayList<>();
  }
}
