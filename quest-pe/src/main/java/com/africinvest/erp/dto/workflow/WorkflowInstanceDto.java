package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkflowInstanceDto {

  private Long id;

  private StatusDto currentStatus;

  private Map<String, Date> history;

  private List<ChecklistDataDto> checklists;
}
