package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.dto.workflow.StatusDefintionDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.exception.DeletedStatusHasActiveRequestException;
import com.africinvest.erp.exception.DeplicateStatusLabelException;
import com.africinvest.erp.exception.FoundDealAtDeletedStatusException;
import org.springframework.transaction.annotation.Transactional;

public interface IStatusWorkflowService {

  @Transactional
  StatusDto updateSplitStatus(Long workflowDefinitionId, StatusDto splitStatusReq);

  @Transactional
  StatusDefintionDto updateStatus(Long workflowDefintionId, StatusDefintionDto statusDefintionDto,
      boolean permitDeleteActiveRequest)
      throws DeplicateStatusLabelException, FoundDealAtDeletedStatusException,
      DeletedStatusHasActiveRequestException;

  @Transactional
  StatusDefintionDto saveStatus(Long customWorkflowId, StatusDefintionDto statusDefintionDto)
      throws DeplicateStatusLabelException;

  StatusDefintionDto getLastStatusByCustomWorkflow(Long customWorkflowId);

  StatusDefintionDto getLastStatusByWorkflowDefinition(Long workflowDefinitionId);
}
