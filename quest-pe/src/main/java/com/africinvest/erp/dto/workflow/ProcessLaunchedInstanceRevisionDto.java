package com.africinvest.erp.dto.workflow;

import lombok.Data;

@Data
public class ProcessLaunchedInstanceRevisionDto {

  private ProcessInstanceSummaryDto processInstanceSummaryDto;
  private ProcessLaunchedInstanceDto processLaunchedInstanceDto;
}
