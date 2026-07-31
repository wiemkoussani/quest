package com.africinvest.erp.service.checklist;

import com.africinvest.erp.dto.checklist.BriefChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import java.util.List;

public interface IChecklistDataService {

  ChecklistDataDto saveChecklistData(ChecklistDataDto checklistDataDto);

  List<BriefChecklistDataDto> getBriefChecklistDataListByWorkflowInstance(Long id);


  ChecklistDataDto getChecklistDataByWorkflowInstanceAndChecklistInstance(Long workflowInstanceId, Long checklistInstanceId);
}
