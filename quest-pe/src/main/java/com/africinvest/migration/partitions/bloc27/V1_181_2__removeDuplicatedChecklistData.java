package com.africinvest.migration.partitions.bloc27;

import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.DynamicStatusModificationRequestRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_181_2__removeDuplicatedChecklistData extends BaseJavaMigration {

  private final ChecklistDataRepository checklistDataRepository =
      SpringUtility.getBean(ChecklistDataRepository.class);
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository =
      SpringUtility.getBean(DynamicStatusModificationRequestRepository.class);
  private final ChecklistTaskRepository checklistTaskRepository =
      SpringUtility.getBean(ChecklistTaskRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<Long> checklistDataToBeDeleted = new ArrayList<>();
    //Order checklist data by workflow instance then by checklist instances
    List<ChecklistData> checklistDataList = checklistDataRepository
        .findByOrderByWorkflowInstance_IdDescChecklistInstance_IdDesc();

    //Keep only the 1st occurrence of checklist instance in each group of workflow instance
    /*
      e.g. Suppose we have these ordered checklist data:
      (wf2,ci3) + (wf2,ci2) + (wf2,ci1) AND (wf1,ci2) + (wf1,ci1).
      We should keep the checklist data with these combinations:
      (wf2,ci3) AND (wf1,ci2)
     */
    ChecklistInstance currentChecklistInstance = null;
    for (ChecklistData checklistData : checklistDataList) {
      ChecklistInstance dataChecklistInstance = checklistData.getChecklistInstance();

      if (dataChecklistInstance == null || dataChecklistInstance.equals(currentChecklistInstance)) {
        checklistDataToBeDeleted.add(checklistData.getId());
      } else {
        currentChecklistInstance = dataChecklistInstance;
      }
    }

    List<DynamicStatusModificationRequest> byCheckListDataIdIn = dynamicStatusModificationRequestRepository
        .findByCheckListData_IdIn(checklistDataToBeDeleted);
    byCheckListDataIdIn.forEach(request -> request.setCheckListData(null));

    checklistTaskRepository.deleteByChecklistDataIdIn(checklistDataToBeDeleted);
    checklistDataRepository.deleteAllById(checklistDataToBeDeleted);


  }

}
