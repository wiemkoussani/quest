package com.africinvest.erp.service.checklist;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.checklist.ChecklistInstanceDto;
import com.africinvest.erp.dto.checklist.CustomChecklistDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;

public interface IChecklistBuilderService {

  CustomChecklistDto saveCustomChecklist(CustomChecklistDto customChecklist);


  ResultListWrapper<CustomChecklistDto> getCustomChecklists(int page, int itemPerPage, String searchQuery);


  List<ChecklistDataDto> getSchemaSubmissionsByWorkflowInstance(Long schema_id, Long workflow_id);

  CustomChecklistDto deleteCustomChecklist(Long id);


  boolean checkFilledChecklist(String definition, String submission);

  ChecklistInstanceDto getChecklistInstanceByChecklistMetaDataId(Long id);

  ChecklistInstanceDto cloneChecklistInstanceByChecklistMetaDataId(Long id);
}
