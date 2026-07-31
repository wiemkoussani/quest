package com.africinvest.erp.dto.deliverables;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricForexRateInfoDto {

  private boolean isLcToFc;

  private boolean isFcToLC;

  private double lcToFcRate;

  private double fcToLcRate;
}
