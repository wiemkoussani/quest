package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DraggableCompanyMetric {

  private String metricName;
  private String key;
  private String templateName;
  private String companyName;
  private Long companyId;
  private Long templateInstanceId;

  public DraggableCompanyMetric() {
  }
}
