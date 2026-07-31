package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryMetricsDto {

  private String countryName;

  private List<CountryStatPerYearDto> statsPerYear;

  public CountryMetricsDto() {
    this.statsPerYear = new ArrayList<CountryStatPerYearDto>();
  }

  public CountryMetricsDto(String countryName) {
    this.countryName = countryName;
  }

  public CountryMetricsDto(Integer year, ReportingDistributionDto countryPercentageDto) {
    this();
    this.countryName = countryPercentageDto.getName();
    this.statsPerYear.add(new CountryStatPerYearDto(year, countryPercentageDto));
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof CountryMetricsDto countryMetricsDto) {
      if (countryMetricsDto.getCountryName().equalsIgnoreCase(this.countryName)) {
        isEqual = true;
      }
    }
    return isEqual;
  }
}
