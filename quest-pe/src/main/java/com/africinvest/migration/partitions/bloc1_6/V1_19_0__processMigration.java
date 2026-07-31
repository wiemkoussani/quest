package com.africinvest.migration.partitions.bloc1_6;

import com.africinvest.erp.domain.workflow.ProcessStepDefinition;
import com.africinvest.erp.repository.workflow.ProcessDefinitionRepository;
import com.africinvest.erp.repository.workflow.ProcessStepDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_19_0__processMigration extends BaseJavaMigration {

  private final ProcessDefinitionRepository processDefinitionRepository = SpringUtility.getBean(
      ProcessDefinitionRepository.class);
  private final ProcessStepDefinitionRepository processStepDefinitionRepository = SpringUtility.getBean(
      ProcessStepDefinitionRepository.class);


  @Override
  //
  public void migrate(Context context) throws Exception {
    processDefinitionRepository.findAll().forEach(processDef -> {
      List<ProcessStepDefinition> steps = processDef.getSteps();
      for (int i = 0; i < processDef.getSteps().size() - 1; i++) {
        steps.get(i).getNextStepDefinitions().add(steps.get(i + 1));
        processStepDefinitionRepository.save(steps.get(i));

      }
    });
  }
}
