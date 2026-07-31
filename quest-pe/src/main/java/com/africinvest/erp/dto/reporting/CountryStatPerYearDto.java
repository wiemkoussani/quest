package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryStatPerYearDto {

  private Integer year;

  private double countryAmount;

  private float countryPercentage;

  private List<ReportingDistributionDto> nodes;

  public CountryStatPerYearDto() {
    this.nodes = new ArrayList<ReportingDistributionDto>();
  }

  public CountryStatPerYearDto(Integer year, ReportingDistributionDto countryPercentageDto) {
    this();
    this.year = year;
    this.countryAmount = countryPercentageDto.getAmount();
    this.countryPercentage = countryPercentageDto.getPercentage();
    this.nodes.addAll(countryPercentageDto.getNodes());
  }
}
