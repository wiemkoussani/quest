package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChecklistDataDto {

  private Long id;

  private String submission;

  private ChecklistInstanceDto checklistInstanceDto;

  private Long workflowInstanceId;
  private Long dealId;


  private Date submissionTime;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();
}
