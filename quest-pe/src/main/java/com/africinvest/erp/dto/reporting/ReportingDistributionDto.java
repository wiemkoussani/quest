package com.africinvest.erp.dto.reporting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingDistributionDto {

  private String name;
  private Double amount;
  private float percentage;

  private List<ReportingDistributionDto> nodes;

  public ReportingDistributionDto() {
    nodes = new ArrayList<ReportingDistributionDto>();
    percentage = 1f;
  }

  public ReportingDistributionDto(String name) {
    this.name = name;
    this.amount = 0d;
    nodes = new ArrayList<ReportingDistributionDto>();
    percentage = 1f;
  }

  public ReportingDistributionDto(String name, Double amount) {
    this.name = name;
    this.amount = amount;
    percentage = 1f;
    nodes = new ArrayList<ReportingDistributionDto>();
  }

  public void addToNodes(ReportingDistributionDto node) {
    this.nodes.add(node);
  }

  public void addToAmount(double amount) {
    this.amount += amount;
  }

  public boolean containsInNodes(String name) {
    return this.nodes.stream().map(n -> n.getName()).anyMatch(n -> n.equals(name));
  }

  public ReportingDistributionDto findNode(String sectorName) {
    return this.nodes.stream().filter(n -> n.getName().equals(sectorName)).findFirst().get();
  }

  public void addAmounts(Double amount) {
    this.amount += amount;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof ReportingDistributionDto dto) {
      if (dto.getName().equals(this.name)) {
        isEqual = true;
      }
    }
    return isEqual;
  }


}
