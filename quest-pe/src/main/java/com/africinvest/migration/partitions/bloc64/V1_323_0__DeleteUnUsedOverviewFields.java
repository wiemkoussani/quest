package com.africinvest.migration.partitions.bloc64;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

public class V1_323_0__DeleteUnUsedOverviewFields extends BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Long> idsToBeDeleted = new ArrayList<>();
    idsToBeDeleted.addAll(overviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS, MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS));
    idsToBeDeleted.addAll(overviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES, MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES));
    idsToBeDeleted.addAll(overviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.OTHERS, MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES));
    idsToBeDeleted.addAll(overviewFieldsRepository.findUnUsedLabelByMandatoryFieldsEnumAndRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL, MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL));
    overviewFieldsRepository.deleteAllById(idsToBeDeleted);
  }
}
