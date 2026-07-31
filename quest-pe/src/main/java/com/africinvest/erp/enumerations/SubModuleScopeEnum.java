package com.africinvest.erp.enumerations;

import lombok.Getter;

@Getter
public enum SubModuleScopeEnum {
  CONTACT_PROFILE("Contact's Profile", ModuleScopeEnum.CONTACT),
  CONTACT_KYC("Contact KYC", ModuleScopeEnum.CONTACT),

  FUND_PROFILE("Fund's Profile", ModuleScopeEnum.FUND),

  COMPANY_PROFILE("Company's Profile", ModuleScopeEnum.COMPANY),

  DEAL_OVERVIEW("Deal's Overview", ModuleScopeEnum.DEAL),
  KEY_FIGURES("Key figures", ModuleScopeEnum.DEAL),
  VALUATION_AT_ENTRY("Valuation at entry", ModuleScopeEnum.DEAL),
  OTHER_DEAL_INFO("Other Deal information", ModuleScopeEnum.DEAL),
  EXIT_OUTLOOK("Exit Outlook", ModuleScopeEnum.DEAL),

  INVESTOR_PROFILE("Investor's Profile", ModuleScopeEnum.INVESTOR),
  INVESTOR_KYC("Investor KYC", ModuleScopeEnum.INVESTOR),

  ESG_SNAPSHOT("ESG SNAPSHOT", ModuleScopeEnum.ESG),


  STAKEHOLDER_PROFILE("Stakeholder's Profile", ModuleScopeEnum.STAKEHOLDER),

  SHAREHOLDER_PROFILE("Shareholder's Profile", ModuleScopeEnum.SHAREHOLDER),

  COMMITTEE_MEMBERSHIP_PROFILE("Committee's Profile", ModuleScopeEnum.COMMITTEE_MEMBER),

  LOAN("LOAN", ModuleScopeEnum.LOAN);


  private final String subModuleName;
  private final ModuleScopeEnum parentModule;

  SubModuleScopeEnum(String subModuleName, ModuleScopeEnum scope) {
    this.subModuleName = subModuleName;
    this.parentModule = scope;
  }


}
