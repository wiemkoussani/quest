package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.HistoryConfigItemDto;
import com.africinvest.erp.dto.workflow.ProcessDefinitionDto;
import com.africinvest.erp.dto.workflow.TransitionItemDto;
import com.africinvest.erp.dto.workflow.TransitionMandatoryFieldsDto;
import com.africinvest.erp.dto.workflow.TransitionPlannedProcessDto;
import com.africinvest.erp.dto.workflow.TransitionSnapshotDto;
import com.africinvest.erp.dto.workflow.TransitionValidatorsDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.enumerations.WorkflowModificationEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface ITransitionWorkflowService {

  @Transactional
  TransitionSnapshotDto saveTransitionSnapshot(Long customWorkflowId,
      List<TransitionItemDto> transitionItemListDto,
      WorkflowModificationEnum workflowModificationEnum);

  TransitionSnapshotDto getLastTransitionSnapshotByCustomWorkflow(Long customWorkflowId)
      throws NullPointerException;

  ResultListWrapper<HistoryConfigItemDto> getHistoryConfigItemList(Long customWorkflowId, int page,
      int itemPerPage);

  WorkflowDefinitionDto getLastWorkflowDefinition() throws WorkflowDefinitionNotFoundException;

  WorkflowDefinitionDto getWorkflowDefinitionById(Long id)
      throws WorkflowDefinitionNotFoundException;

  WorkflowDefinitionDto getLastWorkflowDefinitionById(Long id) throws WorkflowDefinitionNotFoundException;

  TransitionSnapshotDto addTransitionItems(Long workflowDefinitionId,
      List<TransitionItemDto> transitionItemListDto);

  TransitionSnapshotDto updateTransitionValidators(Long workflowDefinitionId,
      List<TransitionValidatorsDto> transitionsValidatorsDto);

  TransitionSnapshotDto updatePlannedProcess(Long workflowDefinitionId,
      List<TransitionPlannedProcessDto> transitionsValidatorsDto);

  TransitionSnapshotDto getTransitionSnapshotByWorkflowDefinition(Long workflowDefinitionId,
      Integer revisionId);

  TransitionSnapshotDto updateMandatoryFields(Long workflowDefinitionId,
      List<TransitionMandatoryFieldsDto> transitionMandatoryFieldsDtoList);

  void switchPlannedProcess(Long oldVersion, ProcessDefinitionDto newVersion);

  @Transactional
  void detachPlannedProcess(Long oldProcessId);
}
