package com.africinvest.erp.dto.deal;

import com.africinvest.erp.enumerations.DealTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestmentDivestmentIndicatorDto {

  private Long dealId;
  private String companyName;
  private DealTypeEnum investmentType;

  // Dates
  private Long investDate;
  private Long valDate;
  private Long exitDate;

  // Equity investments
  private Double investedInEquity;
  private Double investedInEquityCatalog;
  private Double investedInEquityHorsCatalog;
  private Double investedInEquityFree;

  // Debt investments
  private Double investedInDebt;
  private Double investedInDebtCatalog;
  private Double investedInDebtHorsCatalog;
  private Double investedInDebtFree;

  // Totals and percentages
  private Double totalInvested;
  private Double percentHolding;
  private Double percentRealized;

  // Divestment details
  private Float divested;
  private Float divestedPartEquity;
  private Float divestedPartDebt;
  private Double realizedProceeds;
  private Double grossIrr;
}
