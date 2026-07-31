package com.africinvest.migration.partitions.bloc42;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.EnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_242_0__addDealSourcesToEnvironmentOverviewFields extends BaseJavaMigration {

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<EnvironmentOverviewFields> environmentOverviewFields = environmentOverviewFieldsRepository.findAll();

    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> newEnvironmentOverviewConfig = new ArrayList<>();

    EnvironmentOverviewFields environmentOverviewField = new EnvironmentOverviewFields("Deal Sources",
        MandatoryFieldsEnum.AboutDeal_dealSources);

    if (environmentOverviewFields.stream()
        .noneMatch(overviewField -> overviewField.getLabel().equals(environmentOverviewField.getLabel()))) {
      EnvironmentOverviewFields newEnvironmentField = environmentOverviewFieldsRepository.save(environmentOverviewField);
      environmentFields.forEach(
          env -> newEnvironmentOverviewConfig.add(new EnvironmentOverviewFieldsConfigurationEnvironmentFields(newEnvironmentField, env)));
      environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(newEnvironmentOverviewConfig);
    }
  }
}
