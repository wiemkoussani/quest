package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.deal.DealSnapshotDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProcessInstanceDto {

  private Long id;

  private ProcessDefinitionDto processDefinition;

  private DealSnapshotDto deal;

  public ProcessInstanceDto() {
  }
}
