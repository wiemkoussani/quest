package com.africinvest.migration.partitions.bloc6_2;

import com.africinvest.erp.domain.workflow.ProcessInstanceReachedCheckList;
import com.africinvest.erp.domain.workflow.ProcessInstanceReachedFieldsForm;
import com.africinvest.erp.enumerations.ProcessInstanceChecklistStateEnum;
import com.africinvest.erp.enumerations.ProcessInstanceFieldsFormStateEnum;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedChecklistRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceReachedFieldsFormRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_63_1__updateReachedFieldsFormAndChecklistState extends BaseJavaMigration {

  private final ProcessInstanceReachedChecklistRepository reachedChecklistRepository = SpringUtility.getBean(
      ProcessInstanceReachedChecklistRepository.class);
  private final ProcessInstanceReachedFieldsFormRepository reachedFieldsFormRepository = SpringUtility.getBean(
      ProcessInstanceReachedFieldsFormRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<ProcessInstanceReachedFieldsForm> validatedForms = reachedFieldsFormRepository.findAllByState(
        ProcessInstanceFieldsFormStateEnum.VALIDATED);
    validatedForms.stream()
        .forEach(form -> form.setState(ProcessInstanceFieldsFormStateEnum.FINISHED));
    reachedFieldsFormRepository.saveAll(validatedForms);

    List<ProcessInstanceReachedCheckList> validatedChecklists = reachedChecklistRepository.findAllByState(
        ProcessInstanceChecklistStateEnum.VALIDATED);

    validatedForms.stream()
        .forEach(checklist -> checklist.setState(ProcessInstanceFieldsFormStateEnum.FINISHED));
    reachedChecklistRepository.saveAll(validatedChecklists);


  }


}
