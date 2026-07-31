package com.africinvest.erp.service.checklist;

import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.checklist.BriefChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import java.util.List;
import java.util.Set;

public interface IChecklistInstanceService {

  ChecklistInstanceDto saveChecklistInstance(ChecklistInstanceDto checklistInstance);

  ChecklistInstanceDto getChecklistInstance(Long id);

  List<BriefChecklistInstanceDto> getBriefChecklistInstanceListByWorkflowInstance(Long id);

  Set<ChecklistInstance> getWorkflowDefinitionChecklistInstances(WorkflowDefinition lastWorkflowDefinition);
}
