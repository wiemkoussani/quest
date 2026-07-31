package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverablePeriodIdentifierDto {

  private Long id;

  private PeriodDto scenarioPeriod;

  private DeliverableTaskRequestDto taskRequest;
}
