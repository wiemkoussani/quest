package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckListProcessTaskBodyDto {

  private Long id;
  private Long processInstanceId;

  private Long reachedStepId;
  private String dealName;
  private String processName;
  private String processDescription;
  private String stepName;
  private int currentStepRank;
  private int totalProcessStep;
  private String stepDescription;
  private String reasonOfRejection;
  private Long companyId;
  private Long fundId;
  private WorkflowDefinitionDto workflowDefinitionDto;
  private ChecklistInstanceDto checklistInstance;

}
