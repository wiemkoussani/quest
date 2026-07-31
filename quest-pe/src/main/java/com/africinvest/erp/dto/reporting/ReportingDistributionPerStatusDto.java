package com.africinvest.erp.dto.reporting;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingDistributionPerStatusDto {

  private String status;
  private Long Value = 0L;

  public ReportingDistributionPerStatusDto(String status, Long value) {
    this.status = status;
    Value = value;
  }
}
