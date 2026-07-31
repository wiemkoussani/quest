package com.africinvest.migration.partitions.bloc40;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.EnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_233_0__addMissingMainTermsParametersToEnvironmentOverviewFields extends BaseJavaMigration {
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    environmentOverviewFieldsRepository.deleteByRelatedFieldSetEnumAndMandatoryFieldsEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS, MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS);

    List<Parameter> mainTermsParamList = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.MAIN_TERMS);

    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();

    List<EnvironmentOverviewFields> newEnvironmentFields;

    List<EnvironmentOverviewFields> newEnvironmentFieldsToBeSaved = new ArrayList<>();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> newEnvironmentOverviewConfig = new ArrayList<>();

    mainTermsParamList.forEach(parameter -> {
      EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields(parameter.getValue());
      environmentOverviewFields.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
      environmentOverviewFields.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS);
      newEnvironmentFieldsToBeSaved.add(environmentOverviewFields);
    });

    newEnvironmentFields = environmentOverviewFieldsRepository.saveAll(newEnvironmentFieldsToBeSaved);

    newEnvironmentFields.forEach(elt ->
        environmentFields.forEach(env ->
            newEnvironmentOverviewConfig.add(new EnvironmentOverviewFieldsConfigurationEnvironmentFields(elt, env))));

    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(newEnvironmentOverviewConfig);


  }
}
