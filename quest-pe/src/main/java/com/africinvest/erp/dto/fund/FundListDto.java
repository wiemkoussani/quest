package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundListDto {

  private Long id;
  private String FundShortName;
  private String FundStatus;
  private double FundCommitment;
  private Double PaidIn;
  private Double Distributed;
  private Double ResidualValue;
  private Float DPI;
  private Float RVPI;
  private Float TVPI;
  private double NetIrr;
  private double InvestedCapital;
  private double RealizedValue;
  private double UnrealizedValue;
  private double TotalValue;
  private float GrossMOIC;
  private double GrossIRR;
  private String Currency;
}
