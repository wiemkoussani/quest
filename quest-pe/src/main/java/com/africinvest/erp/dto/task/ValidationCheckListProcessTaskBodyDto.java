package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ValidationCheckListProcessTaskBodyDto {

    private Long id;
    private Long processInstanceId;

    private Long reachedStepId;
    private String dealName;
    private Long dealId;
    private String processName;
    private String processDescription;
    private String stepName;
    private String asigneeName;

    private int currentStepRank;
    private int totalProcessStep;
    private String stepDescription;
    private String reasonOfRejection;

    private WorkflowDefinitionDto workflowDefinitionDto;

    private ChecklistDataDto checklistDataDto;
    private ChecklistInstanceDto checklistInstance;
    private Date submissionDate;

}
