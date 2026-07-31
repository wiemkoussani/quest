package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.StatPerYearDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsPerYearDto {

  private String name;

  private List<StatPerYearDto> statsPerYear;

  public MetricsPerYearDto() {
    this.statsPerYear = new ArrayList<StatPerYearDto>();
  }

  public MetricsPerYearDto(String name) {
    this.name = name;
  }

  public MetricsPerYearDto(Integer year, ReportingDistributionDto reportingDistributionDto) {
    this();
    this.name = reportingDistributionDto.getName();
    this.statsPerYear.add(new StatPerYearDto(year, reportingDistributionDto));
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof MetricsPerYearDto sectorMetricsDto) {
      if (sectorMetricsDto.getName().equalsIgnoreCase(this.name)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

}
