package com.africinvest.migration.partitions.bloc54;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.ConfigurableOverviewFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class V1_290_0__UpdateEnvironmentOverviewFieldsForOldData extends BaseJavaMigration {

  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository = SpringUtility.getBean(
      ConfigurableOverviewFieldsRepository.class);
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);
  private final ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository = SpringUtility.getBean(
      ICApprovalInstrumentTypeRepository.class);

  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<ConfigurableOverviewFields> configurableOverviewFields = (List<ConfigurableOverviewFields>) configurableOverviewFieldsRepository.findAll();
    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();
    configurableOverviewFields.forEach(configurableOverviewField -> {
      OverviewFieldRelatedFieldSetEnum overviewFieldRelatedFieldSetEnum;
      MandatoryFieldsEnum mandatoryFieldsEnum;
      AtomicReference<String> fieldLabel = new AtomicReference<>();
      if (configurableOverviewField.getType().equals(ConfigurableOverviewFieldsEnum.MAIN_TERMS)) {
        overviewFieldRelatedFieldSetEnum = OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS;
        mandatoryFieldsEnum = MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS;
        if (configurableOverviewField.getParameterId() != null)
          parameterRepository.findById(configurableOverviewField.getParameterId()).ifPresent(configurbleOverviewField -> fieldLabel.set(configurbleOverviewField.getValue()));

      } else if (configurableOverviewField.getType().equals(ConfigurableOverviewFieldsEnum.KEY_DATE)) {
        overviewFieldRelatedFieldSetEnum = OverviewFieldRelatedFieldSetEnum.COMPANY_DATES;
        mandatoryFieldsEnum = MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES;
        if (configurableOverviewField.getParameterId() != null)
          companyKeyDateParameterRepository.findById(configurableOverviewField.getParameterId()).ifPresent(companyKeyDateParameter -> fieldLabel.set(companyKeyDateParameter.getValue()));

      } else {
        overviewFieldRelatedFieldSetEnum = OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL;
        mandatoryFieldsEnum = MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL;
        if (configurableOverviewField.getParameterId() != null)
          icApprovalInstrumentTypeRepository.findById(configurableOverviewField.getParameterId()).ifPresent(icApprovalInstrumentType -> fieldLabel.set(icApprovalInstrumentType.getValue()));
      }
      List<EnvironmentOverviewFields> environmentOverviewFields = environmentOverviewFieldsRepository.findByLabelAndMandatoryFieldsEnumAndRelatedFieldSetEnum(fieldLabel.get(), overviewFieldRelatedFieldSetEnum, mandatoryFieldsEnum);

      if (fieldLabel.get() != null) {
        if (environmentOverviewFields.isEmpty()) {
          EnvironmentOverviewFields environmentOverviewFieldsToBeSaved = new EnvironmentOverviewFields(fieldLabel.get());
          environmentOverviewFieldsToBeSaved.setMandatoryFieldsEnum(mandatoryFieldsEnum);
          environmentOverviewFieldsToBeSaved.setRelatedFieldSetEnum(overviewFieldRelatedFieldSetEnum);
          EnvironmentOverviewFields savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.save(environmentOverviewFieldsToBeSaved);
          List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> newEnvironmentOverviewConfig = new ArrayList<>();

          environmentFields.forEach(env -> newEnvironmentOverviewConfig.add(new EnvironmentOverviewFieldsConfigurationEnvironmentFields(savedEnvironmentOverviewFields, env)));
          environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(newEnvironmentOverviewConfig);
          configurableOverviewField.setEnvironmentOverviewFields(savedEnvironmentOverviewFields);
        } else if (environmentOverviewFields.size() > 1)
          throw new RuntimeException("Field: " + fieldLabel.get() + " with RelatedFieldSet: " + overviewFieldRelatedFieldSetEnum + " and mandatoryField: " + mandatoryFieldsEnum + "is DUPLICATED in EnvironmentOverviewFields");

        else {
          configurableOverviewField.setEnvironmentOverviewFields(environmentOverviewFields.get(0));
        }
      }

    });
  }
}
