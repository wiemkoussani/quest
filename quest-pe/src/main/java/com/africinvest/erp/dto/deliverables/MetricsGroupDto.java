package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetricsGroupDto {

  private Long templateId;
  private Long templateInstanceId;
  private String label;
  private List<MetricValueDto> metrics = new ArrayList<>();
}
