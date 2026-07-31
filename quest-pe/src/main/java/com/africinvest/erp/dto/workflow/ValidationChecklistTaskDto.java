package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.domain.workflow.ValidationChecklistTask;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ValidationChecklistTaskDto extends TaskDto implements
    TaskBuilder<ValidationChecklistTask, ValidationChecklistTaskDto> {

  private Long validationChecklistTaskId;

  private String deal;

  private String process;
  private Long dealId;
  private String step;
  private Boolean validated;
  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

  private String Checklist;
  private ChecklistDataDto checklistDataDto;

  private Date validationDate;
  private Date submissionDate;


  public ChecklistDataDto getChecklistDataDto() {
    return checklistDataDto;
  }

  public void setChecklistDataDto(ChecklistDataDto checklistDataDto) {
    this.checklistDataDto = checklistDataDto;
  }
}
