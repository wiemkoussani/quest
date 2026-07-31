package com.africinvest.migration.partitions.bloc1_7;

import com.africinvest.erp.enumerations.StepTypeEnum;
import com.africinvest.erp.repository.workflow.ProcessStepDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_22_0__processStepDefinitionTypeMigration extends BaseJavaMigration {

  private final ProcessStepDefinitionRepository stepDefinitionRepository = SpringUtility.getBean(
      ProcessStepDefinitionRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    stepDefinitionRepository.findAll().forEach(stepDefinition -> {
      if (stepDefinition.isHasArtifacts() == true) {
        stepDefinition.setType(StepTypeEnum.DOCUMENTS);
        stepDefinitionRepository.save(stepDefinition);

      } else if (stepDefinition.isHasArtifacts() != true && stepDefinition.getType() == null) {
        stepDefinition.setType(StepTypeEnum.VALIDATION);
        stepDefinitionRepository.save(stepDefinition);

      }
    });
  }
}
