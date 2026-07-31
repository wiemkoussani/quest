package com.africinvest.erp.dto.deal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DealMetricsWithContextDto {

  private Long companyId;
  private Long dealId;
  private DealMetrics dealMetrics;
}