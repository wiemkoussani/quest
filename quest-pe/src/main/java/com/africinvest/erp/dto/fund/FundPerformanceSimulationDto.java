package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundPerformanceSimulationDto {

  private Double distributed;

  private Float dpi;

  private Double paidIn;

  private Double residualValue;

  private Float rvpi;

  private Float tvpi;
}
