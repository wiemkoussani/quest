package com.africinvest.erp.dto.dashboard;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardMapPipelineCompaniesDto {

  private String country;

  private int pipelineCompaniesNumber;

  private double longitude;

  private double latitude;

  public DashboardMapPipelineCompaniesDto(String country, int pipelineCompaniesNumber) {
    this.country = country;
    this.pipelineCompaniesNumber = pipelineCompaniesNumber;
  }

  public DashboardMapPipelineCompaniesDto() {
    // TODO Auto-generated constructor stub
  }
}
