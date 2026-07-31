package com.africinvest.erp.dto.workflow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessInstanceContextDto {

  private Long dealId;

  private Long processDefinitionId;
}
