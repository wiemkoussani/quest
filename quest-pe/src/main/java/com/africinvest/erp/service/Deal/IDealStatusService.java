package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.deal.DealDto;

public interface IDealStatusService {
  Status getStatus(DealDto dealDto, WorkflowDefinition lastWorkflowDefinition);
}
