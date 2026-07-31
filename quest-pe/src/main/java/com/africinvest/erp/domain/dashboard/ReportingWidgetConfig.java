package com.africinvest.erp.domain.dashboard;

import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ReportingWidgetConfig {

  String title;
  String seriesName;
  Boolean withDrilldown;
  String drillDownName;
  Integer drillDownLevels;
  String firstAxeTitle;
  String secondAxeTitle;
  @Column
  @ElementCollection(targetClass = String.class)
  List<String> seriesNames;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public ReportingWidgetConfig(String title, String seriesName, Boolean withDrilldown,
      String drillDownName,
      Integer drillDownLevels, String firstAxeTitle, String secondAxeTitle,
      List<String> seriesNames) {
    this.title = title;
    this.seriesName = seriesName;
    this.withDrilldown = withDrilldown;
    this.drillDownName = drillDownName;
    this.drillDownLevels = drillDownLevels;
    this.firstAxeTitle = firstAxeTitle;
    this.secondAxeTitle = secondAxeTitle;
    this.seriesNames = seriesNames;
  }

  public ReportingWidgetConfig() {
  }
}
