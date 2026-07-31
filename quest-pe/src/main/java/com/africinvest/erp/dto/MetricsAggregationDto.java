package com.africinvest.erp.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsAggregationDto {

  private String groupName;

  private List<MetricsAggregationRow> companies;

  private MetricsAggregationRow vAggregation;

  public MetricsAggregationDto() {
    this.companies = new ArrayList<>();
  }
}
