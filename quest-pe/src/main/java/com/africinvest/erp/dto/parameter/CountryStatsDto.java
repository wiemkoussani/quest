package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.enumerations.CompanyStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryStatsDto {

  private String countryName;
  private Double lat;
  private Double lon;
  private Double irr;
  private Long numberOfExitedCompanies = 0L;
  private Long numberOfInPortfolioCompanies = 0L;

  public CountryStatsDto(Double irr, Long numberOfExitedCompanies,
      Long numberOfInPortfolioCompanies) {
    this.irr = irr;
    this.numberOfExitedCompanies = numberOfExitedCompanies;
    this.numberOfInPortfolioCompanies = numberOfInPortfolioCompanies;
  }

  public CountryStatsDto(CompanyStatusEnum status) {
    if (status.equals(CompanyStatusEnum.EXITED)) {
      this.setNumberOfExitedCompanies(1L);
    } else if (status.equals(CompanyStatusEnum.IN_PORTFOLIO)) {
      this.setNumberOfInPortfolioCompanies(1L);
    }
  }

  public CountryStatsDto() {
  }
}
