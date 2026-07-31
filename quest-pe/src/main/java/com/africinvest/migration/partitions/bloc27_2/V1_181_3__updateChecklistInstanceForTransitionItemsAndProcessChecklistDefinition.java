package com.africinvest.migration.partitions.bloc27_2;

import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.ProcessChecklistDefinition;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.repository.workflow.ChecklistInstanceRepository;
import com.africinvest.erp.repository.workflow.ProcessChecklistDefinitionRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;
import java.util.Optional;

public class V1_181_3__updateChecklistInstanceForTransitionItemsAndProcessChecklistDefinition extends
    BaseJavaMigration {

  private final TransitionItemRepository transitionItemRepository =
      SpringUtility.getBean(TransitionItemRepository.class);
  private final ChecklistInstanceRepository checklistInstanceRepository =
      SpringUtility.getBean(ChecklistInstanceRepository.class);
  private final ProcessChecklistDefinitionRepository processChecklistDefinitionRepository =
      SpringUtility.getBean(ProcessChecklistDefinitionRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    //Update checklist-instances of all transition items
    Iterable<TransitionItem> transitionItems = transitionItemRepository
        .findByChecklistInstanceNotNull();

    transitionItems.forEach(item -> {
      if (item.getChecklistInstance().getCustomChecklist() != null) {
        Optional<ChecklistInstance> byId = checklistInstanceRepository.findByChecklistMetaData_Id(
            item.getChecklistInstance().getCustomChecklist().getId()
        );
        byId.ifPresent(item::setChecklistInstance);
      }
      if (item.getChecklistInstance().getCustomChecklist() == null
          && item.getChecklistInstance().getChecklistMetaData() == null) {
        throw new RuntimeException("A checklist instance with null custom-checklist id "
            + "and null checklistMetaData id, checklist instance id: "
            + item.getChecklistInstance().getId()
        );
      }

    });

    //Update checklist-instances of all Process Checklist Definition
    List<ProcessChecklistDefinition> processChecklistDefinitionList =
        processChecklistDefinitionRepository.findByChecklistInstanceNotNull();

    processChecklistDefinitionList.forEach(definition -> {
      if (definition.getChecklistInstance().getCustomChecklist() != null) {
        Optional<ChecklistInstance> byId = checklistInstanceRepository.findByChecklistMetaData_Id(
            definition.getChecklistInstance().getCustomChecklist().getId()
        );
        byId.ifPresent(definition::setChecklistInstance);
      }
      if (definition.getChecklistInstance().getCustomChecklist() == null
          && definition.getChecklistInstance().getChecklistMetaData() == null) {
        throw new RuntimeException("A checklist instance with null custom-checklist id "
            + "and null checklistMetaData id, checklist instance id: "
            + definition.getChecklistInstance().getId()
        );
      }
    });
  }

}
