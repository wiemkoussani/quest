package com.africinvest.erp.dto.dashboard;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardLastPipelineChangesDto {

  private String company;

  private String country;

  private String status;

  public DashboardLastPipelineChangesDto(String company, String country, String status) {
    this.company = company;
    this.country = country;
    this.status = status;

  }

  public DashboardLastPipelineChangesDto() {
    // TODO Auto-generated constructor stub
  }

}
