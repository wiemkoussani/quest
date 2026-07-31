package com.africinvest.migration.partitions.bloc54;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_289_0__DeleteDuplicatedDynamicParametersLabelsInEnvironmentOverviewFields extends BaseJavaMigration {
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    handleDuplicatedFields(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS, MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS);
    handleDuplicatedFields(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES, MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
    handleDuplicatedFields(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL, MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.deleteUnUsedEnvironmentOverviewFieldsConfigurationEnvironmentFields();
  }

  public void handleDuplicatedFields(OverviewFieldRelatedFieldSetEnum relatedFieldSetEnum, MandatoryFieldsEnum mandatoryFieldsEnum) {
    List<Long> duplicatedFields = environmentOverviewFieldsRepository.findDuplicatedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(relatedFieldSetEnum, mandatoryFieldsEnum);
    duplicatedFields.forEach(id -> {
      EnvironmentOverviewFields environmentOverviewFields = environmentOverviewFieldsRepository.findById(id).orElse(null);
      if (environmentOverviewFields != null) {
        environmentOverviewFieldsRepository.deleteDuplicateEnvironmentOverviewFields(environmentOverviewFields.getId(), environmentOverviewFields.getLabel(), relatedFieldSetEnum, mandatoryFieldsEnum);
      }
    });
  }
}
