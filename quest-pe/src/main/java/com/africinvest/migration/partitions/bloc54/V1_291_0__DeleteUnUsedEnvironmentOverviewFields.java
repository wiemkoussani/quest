package com.africinvest.migration.partitions.bloc54;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

public class V1_291_0__DeleteUnUsedEnvironmentOverviewFields extends BaseJavaMigration {

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Long> idsToBeDeleted = new ArrayList<>();
    idsToBeDeleted.addAll(environmentOverviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS, MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS));
    idsToBeDeleted.addAll(environmentOverviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES, MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES));
    idsToBeDeleted.addAll(environmentOverviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL, MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL));
    environmentOverviewFieldsRepository.deleteAllById(idsToBeDeleted);
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.deleteUnUsedEnvironmentOverviewFieldsConfigurationEnvironmentFields();
  }
}
