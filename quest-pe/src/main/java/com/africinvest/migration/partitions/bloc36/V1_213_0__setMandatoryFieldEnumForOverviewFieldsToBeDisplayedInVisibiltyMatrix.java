package com.africinvest.migration.partitions.bloc36;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;

public class V1_213_0__setMandatoryFieldEnumForOverviewFieldsToBeDisplayedInVisibiltyMatrix extends
    BaseJavaMigration {
  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<OverviewFields> overviewFields = new ArrayList<>();
    OverviewFields overviewField1 = overviewFieldsRepository.findFirstByLabel("Year of Identification");
    if (overviewField1 != null) {
      overviewField1.setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
      overviewField1.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
      overviewFields.add(overviewField1);
    }

    OverviewFields overviewField2 = overviewFieldsRepository.findFirstByLabel("Incorporation Date");
    if (overviewField2 != null) {
      overviewField2.setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
      overviewField2.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
      overviewFields.add(overviewField2);
    }
    OverviewFields overviewField3 = overviewFieldsRepository.findFirstByLabel("Associate");

    if (overviewField3 != null) {
      overviewField3.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_associate);
      overviewFields.add(overviewField3);
    }
    OverviewFields overviewField4 = overviewFieldsRepository.findFirstByLabel("Comment");
    if (overviewField4 != null) {
      overviewField4.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_comments);
      overviewFields.add(overviewField4);
    }
    OverviewFields overviewField5 = overviewFieldsRepository.findFirstByLabel("Salaries");
    if (overviewField5 != null) {
      overviewField5.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_salaries);
      overviewFields.add(overviewField5);
    }
    OverviewFields overviewField6 = overviewFieldsRepository.findFirstByLabel("Anticipated ownership(%)");
    if (overviewField6 != null) {
      overviewField6.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_anticipatedOwnership);
      overviewFields.add(overviewField6);
    }
    OverviewFields overviewField7 = overviewFieldsRepository.findFirstByLabel("Year of start activity");
    if (overviewField7 != null) {
      overviewField7.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_dateOfStartOfActivity);
      overviewFields.add(overviewField7);
    }
    OverviewFields overviewField8 = overviewFieldsRepository.findFirstByLabel("IC Approval");
    if (overviewField8 != null) {
      overviewField8.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_icApproval);
      overviewFields.add(overviewField8);
    }
    OverviewFields overviewField9 = overviewFieldsRepository.findFirstByLabel("Investment date");
    if (overviewField9 != null) {
      overviewField9.setMandatoryFieldsEnum(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES);
      overviewField9.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
      overviewFields.add(overviewField9);
    }
    OverviewFields overviewField10 = overviewFieldsRepository.findFirstByLabel("Shares");
    if (overviewField10 != null) {
      overviewField10.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField10.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField10);
    }
    OverviewFields overviewField11 = overviewFieldsRepository.findFirstByLabel("Preferred shares");
    if (overviewField11 != null) {
      overviewField11.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField11.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField11);
    }
    OverviewFields overviewField12 = overviewFieldsRepository.findFirstByLabel("Bonds");
    if (overviewField12 != null) {
      overviewField12.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField12.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField12);
    }
    OverviewFields overviewField13 = overviewFieldsRepository.findFirstByLabel("Shareholder's loan");
    if (overviewField13 != null) {
      overviewField13.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField13.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField13);
    }
    OverviewFields overviewField14 = overviewFieldsRepository.findFirstByLabel("Repayable advance");
    if (overviewField14 != null) {
      overviewField14.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField14.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField14);
    }
    OverviewFields overviewField15 = overviewFieldsRepository.findFirstByLabel("Subsidy");
    if (overviewField15 != null) {
      overviewField15.setMandatoryFieldsEnum(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL);
      overviewField15.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      overviewFields.add(overviewField15);
    }
    overviewFieldsRepository.saveAll(overviewFields);

  }
}
