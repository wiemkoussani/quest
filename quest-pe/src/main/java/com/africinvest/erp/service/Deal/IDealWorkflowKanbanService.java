package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.DealFilterAndSelectedWorkflowDefinitionDto;
import com.africinvest.erp.dto.deal.DealKanban;
import com.africinvest.erp.dto.deal.DealSnapshotDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IDealWorkflowKanbanService {

  @Transactional
  DealKanban getInitDealKanban(int page, int itemPerPage, boolean relatedWorkflowVersion)
      throws WorkflowDefinitionNotFoundException;

  @Transactional
  DealKanban getDealKanban(int page, int itemPerPage, Long workflowDefinitionId,
      Long customWorkflowId,
      boolean isCombineMode, boolean isSynonymMode) throws WorkflowDefinitionNotFoundException;

  @Transactional
  List<DealSnapshotDto> getDealKanbanSection(int page, int itemPerPage, String statusLabel,
      Long workflowDefinitionId);

  DealKanban getFiltredDealKanban(
      DealFilterAndSelectedWorkflowDefinitionDto filterAndWorkflowCluster, int page,
      int itemsPerPage);

  List<DealSnapshotDto> getFiltredDealKanbanSection(Long workFlowDefinitionId,
      DealFilterAndSelectedWorkflowDefinitionDto filterAndWorkflow,
      int page, int itemPerPage, String statusLabel);
}
