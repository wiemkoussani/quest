package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ManagementFeesStatsByYearDto {

  private float managementFeesPercentage;

  private Double firstSemesterAmount;

  private Double secondSemesterAmount;

  private Integer year;

  public ManagementFeesStatsByYearDto() {

  }
}
