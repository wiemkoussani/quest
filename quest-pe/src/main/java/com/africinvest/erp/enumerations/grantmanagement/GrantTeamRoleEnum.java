package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum GrantTeamRoleEnum {
  INVESTMENT_SUPPORT_MANAGER(0), FINANCIAL_DIRECTION(1), GENERAL_MANAGER(2);

  private int value;

}
