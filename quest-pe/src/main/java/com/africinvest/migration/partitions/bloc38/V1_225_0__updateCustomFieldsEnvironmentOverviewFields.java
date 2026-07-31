package com.africinvest.migration.partitions.bloc38;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.erp.repository.parameter.EnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_225_0__updateCustomFieldsEnvironmentOverviewFields extends
    BaseJavaMigration {

  private final CustomFieldRepository customFieldRepository = SpringUtility.getBean(
      CustomFieldRepository.class);
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);
  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository = SpringUtility.getBean(
      CompanyKeyDateParameterRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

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
    List<CustomField> customFields = customFieldRepository.findAll();
    List<CustomField> fieldsToUpdate = new ArrayList<>();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configs = new ArrayList<>();
    for (CustomField customField : customFields) {
      EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields();

      if (customField.getRelatedOverviewField() != null) {
        if (customField.getRelatedOverviewField().getMandatoryFieldsEnum() != null) {
          environmentOverviewFields = new EnvironmentOverviewFields(
              customField.getFieldName(),
              customField.getRelatedOverviewField().getMandatoryFieldsEnum()
          );
        } else {
          environmentOverviewFields = new EnvironmentOverviewFields(
              customField.getFieldName()
          );
        }
        if (customField.getRelatedOverviewField().getRelatedFieldSetEnum() != null) {
          environmentOverviewFields.setRelatedFieldSetEnum(customField.getRelatedOverviewField().getRelatedFieldSetEnum());
        }
      } else if (customField.getParentFieldSet() != null && customField.getParentFieldSet().getCustomForm().getEntityScope()
          .equals(SubModuleScopeEnum.COMPANY_PROFILE)) {
        if (customField.getParentFieldSet().getFieldsetName().equals("Activity"))
          environmentOverviewFields = new EnvironmentOverviewFields(customField.getFieldName(), MandatoryFieldsEnum.Custom_CompanyOverviews, OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY);
        else if (customField.getParentFieldSet().getFieldsetName().equals("Main terms"))
          environmentOverviewFields = new EnvironmentOverviewFields(customField.getFieldName(), MandatoryFieldsEnum.Custom_CompanyOverviews, OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_TERMS);
        else if (customField.getParentFieldSet().getFieldsetName().equals("Region"))
          environmentOverviewFields = new EnvironmentOverviewFields(customField.getFieldName(), MandatoryFieldsEnum.Custom_CompanyOverviews, OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
        else if (customField.getParentFieldSet().getFieldsetName().equals("Main Information"))
          environmentOverviewFields = new EnvironmentOverviewFields(customField.getFieldName(), MandatoryFieldsEnum.Custom_CompanyOverviews, OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        else
          environmentOverviewFields = new EnvironmentOverviewFields(customField.getFieldName(), customField.getParentFieldSet().getFieldsetName());
      } else {
        continue;
      }


      EnvironmentOverviewFields savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.save(environmentOverviewFields);
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(savedEnvironmentOverviewFields, environmentFields_ERP);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(savedEnvironmentOverviewFields, environmentFields_COMPANY);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);

      customField.setRelatedEnvironmentOverviewField(savedEnvironmentOverviewFields);

      fieldsToUpdate.add(customField);
    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(configs);
    customFieldRepository.saveAll(fieldsToUpdate);


    List<EnvironmentOverviewFields> environmentOverviewFieldsIcApprovalRelated = new ArrayList<>();
    List<OverviewFields> overviewFieldsIcApprovalRelated = overviewFieldsRepository.findAllByRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
    overviewFieldsIcApprovalRelated.forEach(overviewFields -> {
      EnvironmentOverviewFields environmentOverviewField = new EnvironmentOverviewFields(
          overviewFields.getLabel(),
          overviewFields.getMandatoryFieldsEnum(),
          overviewFields.getRelatedFieldSetEnum()
      );
      environmentOverviewFieldsIcApprovalRelated.add(environmentOverviewField);
    });
    List<EnvironmentOverviewFields> savedEnvironmentOverviewFieldsIcApprovalRelated =
        environmentOverviewFieldsRepository.saveAll(environmentOverviewFieldsIcApprovalRelated);
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> icApprovalConfigs = new ArrayList<>();
    for (EnvironmentOverviewFields field : savedEnvironmentOverviewFieldsIcApprovalRelated) {
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(field, environmentFields_ERP);
      icApprovalConfigs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(field, environmentFields_COMPANY);
      icApprovalConfigs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(icApprovalConfigs);


    List<EnvironmentOverviewFields> environmentOverviewFieldsKeyDates = new ArrayList<>();
    List<CompanyKeyDateParameter> overviewFieldsKeys = companyKeyDateParameterRepository.findCompanyKeyDateParameterByActive();
    overviewFieldsKeys.forEach(overviewFields -> {
      EnvironmentOverviewFields environmentOverviewField = new EnvironmentOverviewFields(
          overviewFields.getValue(),
          MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES,
          OverviewFieldRelatedFieldSetEnum.COMPANY_DATES
      );
      environmentOverviewFieldsKeyDates.add(environmentOverviewField);
    });

    List<EnvironmentOverviewFields> savedEnvironmentOverviewFieldsKeys =
        environmentOverviewFieldsRepository.saveAll(environmentOverviewFieldsKeyDates);
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> keysConfigs = new ArrayList<>();
    for (EnvironmentOverviewFields field : savedEnvironmentOverviewFieldsKeys) {
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(field, environmentFields_ERP);
      keysConfigs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(field, environmentFields_COMPANY);
      keysConfigs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(keysConfigs);
  }
}
