package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.enumerations.MetricPeriodMarkEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PeriodMarkRequest {

  private String identifier;
  private Long companyId;
  private MetricPeriodMarkEnum mark;
  private boolean revokeRequest = false;
}
