package com.africinvest.erp.dto.relations;

import lombok.Getter;

@Getter
public enum LinkTypeScopeEnum {
  COMPANY_KEY_CONTACT("Company key contact"),
  FUNDRAISING_AGENT("Fundraising Agent"),
  FUND_GOVERNANCE("Fund Governance"),
  SHAREHOLDER("DEAL.DEAL_ITEMS.SHAREHOLDERS"),
  ESG("ESG "),
  INVESTOR_KEY_CONTACT("Investor Key Contact"),
  INVESTOR("Investor"),
  STAKEHOLDER("DEAL.STAKEHOLDER"),
  COMPANY_GOVERNANCE("Company Governance"),
  OTHER_LINKS("CONTACTS.LINKS");


  private final String labelKey;

  LinkTypeScopeEnum(String labelKey) {
    this.labelKey = labelKey;
  }
}
