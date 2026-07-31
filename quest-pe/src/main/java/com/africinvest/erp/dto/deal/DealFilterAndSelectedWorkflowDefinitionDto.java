package com.africinvest.erp.dto.deal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealFilterAndSelectedWorkflowDefinitionDto {

  private DealWorkflowFilterDto filter;
  private Long customWorkflowId;

}
