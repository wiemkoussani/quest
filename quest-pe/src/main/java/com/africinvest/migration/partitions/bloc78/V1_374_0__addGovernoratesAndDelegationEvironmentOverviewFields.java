package com.africinvest.migration.partitions.bloc78;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.parameter.EnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_374_0__addGovernoratesAndDelegationEvironmentOverviewFields extends
    BaseJavaMigration {

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);
  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<EnvironmentOverviewFields> environmentOverviewFieldsList = new ArrayList<>();
    EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields("Governorate",
        MandatoryFieldsEnum.AboutCompany_governorate);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Delegation", MandatoryFieldsEnum.AboutCompany_delegation);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    List<EnvironmentOverviewFields> savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.saveAll(
        environmentOverviewFieldsList);
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configs = new ArrayList<>();

    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();
    EnvironmentFields environmentFields_ERP = null;
    EnvironmentFields environmentFields_COMPANY = null;

    for (EnvironmentFields env : environmentFields) {
      if (env.getEnvironment().equals(QuestAppTypeEnum.ERP)) {
        environmentFields_ERP = env;
      } else if (env.getEnvironment().equals(QuestAppTypeEnum.COMPANY)) {
        environmentFields_COMPANY = env;
      }
    }

    for (EnvironmentOverviewFields overviewFields : savedEnvironmentOverviewFields) {
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_ERP);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_COMPANY);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);

    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(configs);

  }
}
