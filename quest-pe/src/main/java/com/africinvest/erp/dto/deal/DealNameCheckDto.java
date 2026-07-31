package com.africinvest.erp.dto.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealNameCheckDto {

  private String name;

  private String shortName;

  private String uniqueIdentifier;

  private Long firstInvestmentId;

  private Long secondInvestmentId;

  private Boolean isCoInvestment;

  public DealNameCheckDto() {
  }

  public DealNameCheckDto(String name, String shortName, Long firstInvestmentId,
                          Long secondInvestmentId, Boolean isCoInvestment) {
    this.name = name;
    this.shortName = shortName;
    this.firstInvestmentId = firstInvestmentId;
    this.secondInvestmentId = secondInvestmentId;
    this.isCoInvestment = isCoInvestment;
  }
}
