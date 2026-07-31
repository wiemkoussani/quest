package com.africinvest.migration.partitions.bloc42;

import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsStatusConfigurationRepository;
import com.africinvest.erp.repository.workflow.ProcessMandatoryFieldsDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

public class V1_243_0__deleteBusinessDescriptionMandatoryField extends BaseJavaMigration {

  private final Environment env = SpringUtility.getBean(Environment.class);

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository = SpringUtility.getBean(
      OverviewFieldsStatusConfigurationRepository.class
  );

  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository = SpringUtility.getBean(
      ProcessMandatoryFieldsDefinitionRepository.class);

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    /*** for iandp ***/
    if ("iandp".equals(env.getProperty("application.client"))) {
      Long overviewFieldId = overviewFieldsRepository.findByLabel("Business Description").getId();
      List<OverviewFieldsStatusConfiguration> updatedConfigurations = overviewFieldsStatusConfigurationRepository.findAll().stream()
          .filter(
              overviewFieldsStatusConfiguration -> overviewFieldsStatusConfiguration.getAssociatedField().getId().equals(overviewFieldId))
          .map(overviewFieldsStatusConfiguration -> {
            overviewFieldsStatusConfiguration.setMandatory(false);
            return overviewFieldsStatusConfiguration;
          })
          .toList();
      overviewFieldsStatusConfigurationRepository.saveAll(updatedConfigurations);

      List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitions = processMandatoryFieldsDefinitionRepository.findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
          MandatoryFieldsEnum.AboutCompany_businessDescription);
      processMandatoryFieldsDefinitions.forEach(processMandatoryFieldsDefinition -> {
        processMandatoryFieldsDefinition.getMandatoryFields()
            .remove(MandatoryFieldsEnum.AboutCompany_businessDescription);
      });
      processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitions);
    }
  }
}
