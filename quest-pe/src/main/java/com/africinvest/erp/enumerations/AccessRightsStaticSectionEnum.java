package com.africinvest.erp.enumerations;

import lombok.Getter;

public enum AccessRightsStaticSectionEnum {


  CONTACT_PROFILE("CONTACTS.NEW_PROFILE", 1, AccessRightsModuleEnum.CONTACT),
  CONTACT_ACTIVITIES("CONTACTS.CONTACTS_ITEMS.ACTIVITIES", 2, AccessRightsModuleEnum.CONTACT),
  CONTACT_FOLLOW_UP("CONTACTS.CONTACTS_ITEMS.CONTACT_FOLLOW_UP", 3, AccessRightsModuleEnum.CONTACT),
  CONTACT_ALERTS("CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS", 4, AccessRightsModuleEnum.CONTACT),
  CONTACT_DOCUMENTS("CONTACTS.CONTACTS_ITEMS.DOCUMENTS", 5, AccessRightsModuleEnum.CONTACT),
  CONTACT_KYC("CONTACTS.CONTACTS_ITEMS.KYC", 6, AccessRightsModuleEnum.CONTACT),
  CONTACT_RELATIONS("CONTACTS.CONTACTS_ITEMS.RELATIONS", 7, AccessRightsModuleEnum.CONTACT),
  CONTACT_LINKS("CONTACTS.CONTACTS_ITEMS.LINKS", 8, AccessRightsModuleEnum.CONTACT),

  COMPANY_PROFILE("COMPANY.COMPANY_ITEMS.PROFILE", 1, AccessRightsModuleEnum.COMPANY),
  COMPANY_ACCESS_RIGHTS("COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS", 2, AccessRightsModuleEnum.COMPANY),
  COMPANY_ALERTS("COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES", 3, AccessRightsModuleEnum.COMPANY),
  COMPANY_FINANCIAL("COMPANY.COMPANY_ITEMS.FINANCIALS", 4, AccessRightsModuleEnum.COMPANY),
  COMPANY_ESG("COMPANY.COMPANY_ITEMS.ESG", 5, AccessRightsModuleEnum.COMPANY),
  COMPANY_COMMITTEE("COMPANY.COMPANY_ITEMS.COMMITTEE", 6, AccessRightsModuleEnum.COMPANY),
  COMPANY_FOLLOW_UP("COMPANY.COMPANY_ITEMS.FOLLOW_UP", 7, AccessRightsModuleEnum.COMPANY),
  COMPANY_RELATIONS("COMPANY.COMPANY_ITEMS.RELATIONS", 8, AccessRightsModuleEnum.COMPANY),

  INVESTOR_PROFILE("INVESTORS.PROFILE", 1, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_ALERTS("INVESTORS.ALERTS_AND_REMINDERS", 2, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_FUNDS("INVESTORS.FUNDS", 3, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_VEHICLES("INVESTORS.VEHICLES", 4, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_FUND_RAISING("INVESTORS.FUND_RAISING", 5, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_CONTACTS("DEAL.DEAL_ITEMS.KEY_CONTACT", 6, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_ACTIVITIES("INVESTORS.ACTIVITIES", 7, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_FOLLOW_UP("INVESTORS.FOLLOW_UP", 8, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_ROLE_ACCESS_MANAGEMENT("INVESTORS.ACCESS_RIGHTS", 9, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_RELATIONS("INVESTORS.RELATIONS", 10, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_BANK_ACCOUNT("INVESTORS.BANK_ACCOUNTS", 11, AccessRightsModuleEnum.INVESTOR),
  INVESTOR_CHAT("INVESTORS.CHAT", 12, AccessRightsModuleEnum.INVESTOR),

  FUND_PROFILE("FUND.FUND_ITEMS.PROFILE", 1, AccessRightsModuleEnum.FUND),
  FUND_TEAM("FUND.FUND_ITEMS.TEAM", 2, AccessRightsModuleEnum.FUND),
  FUND_INVESTORS("FUND.FUND_ITEMS.INVESTORS", 3, AccessRightsModuleEnum.FUND),
  FUND_VALUATION("FUND.FUND_ITEMS.VALUATION", 4, AccessRightsModuleEnum.FUND),
  FUND_PORTFOLIO_MANAGEMENT("FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT", 5, AccessRightsModuleEnum.FUND),
  FUND_FUND_RAISING_AND_ACTIVITIES("FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES", 6, AccessRightsModuleEnum.FUND),
  FUND_DOCUMENTS("FUND.DOCUMENTS", 7, AccessRightsModuleEnum.FUND),
  FUND_ACCESS_RIGHTS("FUND.FUND_ITEMS.ACCESS_RIGHTS", 8, AccessRightsModuleEnum.FUND),
  FUND_FINANCIAL_STATEMENTS("FUND.FUND_ITEMS.FINANCIAL_STATEMENTS", 9, AccessRightsModuleEnum.FUND),
  FUND_COMMITTEE("FUND.COMMITTEE", 10, AccessRightsModuleEnum.FUND),
  FUND_FOLLOW_UP("FUND.FOLLOW_UP", 11, AccessRightsModuleEnum.FUND),
  FUND_ALERTS("CONTACTS.ALERTS", 12, AccessRightsModuleEnum.FUND),
  FUND_RELATIONS("FUND.FUND.RELATIONS", 13, AccessRightsModuleEnum.FUND),
  FUND_FORUM("FUND.FUND_ITEMS.FORUM", 14, AccessRightsModuleEnum.FUND),

  PIPELINE_PROFILE("DEAL.DEAL_ITEMS.PROFILE", 1, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_ALERTS("DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES", 2, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_PROCESS("DEAL.DEAL_ITEMS.PROCESS", 3, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_FEES("DEAL.DEAL_ITEMS.FEES", 4, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_INVESTMENT_CASHFLOW("DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW", 5, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_VALUATION("DEAL.DEAL_ITEMS.VALUATION", 6, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_POSITION("DEAL.DEAL_ITEMS.POSITION", 7, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_COMMITTEE("DEAL.DEAL_ITEMS.COMMITTEE", 8, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_FOLLOW_UP("DEAL.DEAL_ITEMS.FOLLOW_UP", 9, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_LOANS("DEAL.DEAL_ITEMS.LOANS", 10, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_FINANCIALS("DEAL.DEAL_ITEMS.FINANCIALS", 11, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_METRICS("DEAL.DEAL_ITEMS.METRICS", 12, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_ESG("DEAL.DEAL_ITEMS.ESG", 13, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_VALUE_CREATION_PLAN("DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN", 14, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_TEAM("DEAL.DEAL_ITEMS.TEAM", 15, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_CHECKLIST("DEAL.DEAL_ITEMS.CHECKLIST", 16, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_EXIT("DEAL.DEAL_ITEMS.EXIT", 17, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_ACCESS_RIGHTS("DEAL.DEAL_ITEMS.ACCESS_RIGHTS", 18, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_FORUM("DEAL.DEAL_ITEMS.FORUM", 19, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_HISTORY("AUDIT.VIEW_HISTORY", 20, AccessRightsModuleEnum.PIPELINE),
  PIPELINE_INSTRUMENTS("DEAL.DEAL_ITEMS.INSTRUMENTS", 21, AccessRightsModuleEnum.PIPELINE),

  COMMITTEE_PROFILE("COMMITTEE.DETAILS", 1, AccessRightsModuleEnum.COMMITTEE),
  COMMITTEE_FOLLOW_UP("COMMITTEE.FOLLOW_UP", 2, AccessRightsModuleEnum.COMMITTEE),
  COMMITTEE_SIGNATURE("COMMITTEE.SIGNATURE", 3, AccessRightsModuleEnum.COMMITTEE),
  COMMITTEE_PRESENCE_FORM("COMMITTEE.PRESENCE_FORM", 4, AccessRightsModuleEnum.COMMITTEE),

  VEHICLE_PROFILE("INVESTORS.PROFILE", 1, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_ALERTS("INVESTORS.ALERTS_AND_REMINDERS", 2, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_FUNDS("INVESTORS.FUNDS", 3, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_FUND_RAISING("INVESTORS.FUND_RAISING", 4, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_CONTACTS("DEAL.DEAL_ITEMS.KEY_CONTACT", 5, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_ACTIVITIES("INVESTORS.ACTIVITIES", 6, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_FOLLOW_UP("INVESTORS.FOLLOW_UP", 7, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_BANK_ACCOUNT("INVESTORS.BANK_ACCOUNTS", 8, AccessRightsModuleEnum.VEHICLE),
  VEHICLE_CHAT("INVESTORS.CHAT", 9, AccessRightsModuleEnum.VEHICLE);


  private final String visibilityKey;
  @Getter
  @Deprecated
  private final int sortRank;
  @Getter
  private final AccessRightsModuleEnum accessRightsModuleEnum;

  AccessRightsStaticSectionEnum(String visibilityKey, int sortRank, AccessRightsModuleEnum accessRightsModuleEnum) {
    this.sortRank = sortRank;
    this.accessRightsModuleEnum = accessRightsModuleEnum;
    this.visibilityKey = visibilityKey;
  }


  public static String getStaticAccessRightsSectionNameByVisibilityKeyAndModule(String visibilityKey, AccessRightsModuleEnum module) {
    for (AccessRightsStaticSectionEnum entry : values()) {
      if (entry.visibilityKey.equals(visibilityKey) && entry.accessRightsModuleEnum == module) {
        return entry.name();
      }
    }
    return null;
  }

  public static AccessRightsStaticSectionEnum getStaticAccessRightsSectionByVisibilityKeyAndModule(String visibilityKey, String module) {
    if (visibilityKey == null || module == null) {
      return null;
    }
    for (AccessRightsStaticSectionEnum entry : values()) {
      if (entry.visibilityKey.equals(visibilityKey) &&
          entry.accessRightsModuleEnum.name().equals(module)) {
        return entry;
      }
    }
    return null;
  }

  public static AccessRightsStaticSectionEnum getByVisibilityKey(String visibilityKey) {
    if (visibilityKey == null) {
      return null;
    }
    for (AccessRightsStaticSectionEnum entry : values()) {
      if (entry.visibilityKey.equals(visibilityKey)) {
        return entry;
      }
    }
    return null;
  }

}

