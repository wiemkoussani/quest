package com.africinvest.erp.dto.checklist;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChecklistInstanceDto {

  private Long id;
  private String definition;
  private CustomChecklistDto customChecklist;
  private CustomChecklistDto checklistMetaData;
  private Date creationTime;
}
