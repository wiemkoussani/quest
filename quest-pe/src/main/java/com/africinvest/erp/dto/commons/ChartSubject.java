package com.africinvest.erp.dto.commons;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChartSubject {

  private Long companyId;
  private Long templateInstanceId;
  private String key;
  private String metricName;
  private String companyName;
}
