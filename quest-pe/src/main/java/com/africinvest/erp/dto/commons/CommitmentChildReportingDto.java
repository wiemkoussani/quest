package com.africinvest.erp.dto.commons;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitmentChildReportingDto {

  private String name;
  private Double amount;
  private String parentName;

  public CommitmentChildReportingDto(String name, Double amount, String parentName) {
    this.name = name;
    this.amount = amount;
    this.parentName = parentName;
  }
}
