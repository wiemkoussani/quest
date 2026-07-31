package com.africinvest.migration.partitions.bloc27;

import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.ChecklistInstanceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_181_1__updateOldChecklistData extends BaseJavaMigration {

  private final ChecklistDataRepository checklistDataRepository = SpringUtility.getBean(
      ChecklistDataRepository.class);
  private final ChecklistInstanceRepository checklistInstanceRepository = SpringUtility.getBean(
      ChecklistInstanceRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<ChecklistData> checklistDataList = checklistDataRepository
        .findByOrderByWorkflowInstance_IdDescChecklistInstance_IdDesc();

    checklistDataList.forEach(checklistData -> {
      if (checklistData.getChecklistInstance() != null
          && checklistData.getChecklistInstance().getCustomChecklist() != null) {

        Optional<ChecklistInstance> byId = checklistInstanceRepository.findByChecklistMetaData_Id(
            checklistData
                .getChecklistInstance()
                .getCustomChecklist()
                .getId()
        );

        byId.ifPresent(checklistData::setChecklistInstance);
      }
    });
  }

}
