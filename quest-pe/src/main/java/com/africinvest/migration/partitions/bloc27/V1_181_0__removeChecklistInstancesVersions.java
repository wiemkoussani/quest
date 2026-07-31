package com.africinvest.migration.partitions.bloc27;

import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.CustomChecklist;
import com.africinvest.erp.repository.workflow.ChecklistInstanceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_181_0__removeChecklistInstancesVersions extends BaseJavaMigration {


  private final ChecklistInstanceRepository checklistInstanceRepository = SpringUtility.getBean(
      ChecklistInstanceRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<ChecklistInstance> all = checklistInstanceRepository.findByOrderByCustomChecklist_IdDescIdDesc();

    if (all.isEmpty()) {
      return;
    }

    CustomChecklist usedCustomChecklist = null;

    for (ChecklistInstance checklistInstance : all) {
      if (usedCustomChecklist == null
          || !usedCustomChecklist.equals(checklistInstance.getCustomChecklist())
      ) {

        usedCustomChecklist = checklistInstance.getCustomChecklist();
        checklistInstance.setChecklistMetaData(usedCustomChecklist);
        checklistInstance.setCustomChecklist(null);
      }
    }


  }


}
