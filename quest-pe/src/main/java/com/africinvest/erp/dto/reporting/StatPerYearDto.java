package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatPerYearDto {

  private Integer year;

  private double amount;

  private float percentage;

  private List<ReportingDistributionDto> nodes;

  public StatPerYearDto() {
    this.nodes = new ArrayList<ReportingDistributionDto>();
  }

  public StatPerYearDto(Integer year, ReportingDistributionDto reportingDistributionDto) {
    this();
    this.year = year;
    this.amount = reportingDistributionDto.getAmount();
    this.percentage = reportingDistributionDto.getPercentage();
    this.nodes.addAll(reportingDistributionDto.getNodes());
  }
}
