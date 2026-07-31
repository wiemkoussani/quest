package com.africinvest.erp.enumerations;

import lombok.Getter;

@Getter

public enum OverviewFieldRelatedFieldSetEnum {
    COMPANY_MAIN_INFORMATION, COMPANY_REGION, COMPANY_OTHER_INFORMATION,
    COMPANY_ACTIVITY, COMPANY_MAIN_FINANCIALS, COMPANY_SHAREHOLDING, COMPANY_DATES,

    DEAL_PROFILE_ALL, DEAL_KEY_FIGURES, DEAL_MAIN_TERMS(true),
    DEAL_MULTIPLES_AT_ENTRY, DEAL_IC_APPROVAL, DEAL_OTHER_INFORMATION, OTHERS,
    CUSTOM_DEAL_OVERVIEWS_FIELDSETS,
    COMPANY_MAIN_TERMS(true), MAIN_TERMS(DEAL_MAIN_TERMS, COMPANY_MAIN_TERMS), DEAL_CASH_IN_OUT(true), DEAL_MAIN_INFORMATION(true), DEAL_PROFILE(DEAL_CASH_IN_OUT, DEAL_MAIN_INFORMATION)
    ,CUSTOM_COMPANY_OVERVIEWS_FIELDSETS,COMPANY_INTERNAL_CONTACTS;


    private OverviewFieldRelatedFieldSetEnum primaryFieldSet;

    private OverviewFieldRelatedFieldSetEnum secondaryFieldSet;

    private boolean isSubSet = false;

  OverviewFieldRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum primaryFieldSet,
      OverviewFieldRelatedFieldSetEnum secondaryFieldSet) {
    this.primaryFieldSet = primaryFieldSet;
    this.primaryFieldSet.isSubSet = true;
    this.secondaryFieldSet = secondaryFieldSet;
    this.secondaryFieldSet.isSubSet = true;
    this.isSubSet = false;

  }

  OverviewFieldRelatedFieldSetEnum() {
    this.isSubSet = false;
  }

  OverviewFieldRelatedFieldSetEnum(boolean isSubSet) {
    this.isSubSet = isSubSet;
  }

}
