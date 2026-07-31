package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskChecKlistDto {

  private boolean isSkipped;
  private ChecklistDataDto checklistData;
}
