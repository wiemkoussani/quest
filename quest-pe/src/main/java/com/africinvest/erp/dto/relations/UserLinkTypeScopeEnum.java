package com.africinvest.erp.dto.relations;


import lombok.Getter;

@Getter
public enum UserLinkTypeScopeEnum {
  FUND_TEAM_MEMBER("Fund Team Member"),
  DEAL_TEAM_MEMBER("Deal Team Member");

  private final String labelKey;


  UserLinkTypeScopeEnum(String labelKey) {
    this.labelKey = labelKey;
  }
}
