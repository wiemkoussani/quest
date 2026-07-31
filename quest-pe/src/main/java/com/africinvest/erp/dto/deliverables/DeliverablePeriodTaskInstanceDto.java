package com.africinvest.erp.dto.deliverables;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverablePeriodTaskInstanceDto {

  private Long id;

  private DeliverablePeriodIdentifierDto periodIdentifier;

  private TemplateDataDto templateData;

  private DeliverableTaskDto taskInstance;
}
