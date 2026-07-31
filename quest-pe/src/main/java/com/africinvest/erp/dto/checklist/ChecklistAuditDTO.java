package com.africinvest.erp.dto.checklist;

import java.util.List;
import lombok.Data;

@Data
public class ChecklistAuditDTO {

  CustomChecklistDto customChecklist;
  @Deprecated
  List<ChecklistInstanceDto> checklistInstances;
  ChecklistInstanceDto checklistInstance;
}
