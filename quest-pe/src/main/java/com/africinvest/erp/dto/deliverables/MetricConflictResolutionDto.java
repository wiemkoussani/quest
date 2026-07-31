package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricConflictResolutionDto {

  private List<MetricTemplateInstanceDto> preservedMetrics;

  private List<MetricTemplateInstanceDto> deletedMetrics;

  public MetricConflictResolutionDto() {
    this.preservedMetrics = new ArrayList<MetricTemplateInstanceDto>();
    this.deletedMetrics = new ArrayList<MetricTemplateInstanceDto>();
  }
}
