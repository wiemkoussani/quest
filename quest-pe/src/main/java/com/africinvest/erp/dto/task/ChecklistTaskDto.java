package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.workflow.ChecklistTask;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessTaskTypeEnum;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChecklistTaskDto extends TaskDto implements
    TaskBuilder<ChecklistTask, ChecklistTaskDto> {

  private Long checklistTaskId;

  private String deal;
  private DealDetailsDto dealDetails;

  private String process;

  private String step;

  private ChecklistDataDto checklistDataDto;

  private ChecklistInstanceDto checklistInstance;

  private Boolean validated;

  private AIUserDto delegateUser;

  private ProcessTaskTypeEnum processType;

  private Integer validationRequired;

}
