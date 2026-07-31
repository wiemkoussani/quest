package com.africinvest.erp.enumerations.grantmanagement;

import com.africinvest.erp.domain.grantManagement.ApprovedInvestmentPlan;
import com.africinvest.erp.domain.grantManagement.DecisionFinancialPlan;
import lombok.AllArgsConstructor;
import lombok.Getter;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;

@AllArgsConstructor
@Getter
public enum GrantDecisionFieldsEnum {
  //Investment Plan fields

  LAND(29),
  CIVIL_ENGINEERING_EXPENDITURE(30),
  FURNISHING_EXPENDITURE(31),
  IMPORTED_EQUIPMENT(32),
  LOCAL_EQUIPMENT(33),
  TRANSPORTATION_EQUIPMENT(34),
  APPROACH_AND_MISCELLANEOUS_EXPENSES(35),
  WORKING_CAPITAL(36),

  //Financial plan fields
  SOCIAL_CAPITAL(2),
  EQUITY_CAPITAL(3),
  ASSOCIATED_CURRENT_ACCOUNTS(4),
  TERM_CREDIT(5),
  MEDIUM_TERM_CREDIT(6),
  SHORT_TERM_CREDIT(7),
  LEASING_CREDIT(8),
  FOREIGN_CREDIT(9),
  LOCAL_SUPPLIER_CREDIT(10),
  FOREIGN_SUPPLIER_CREDIT(11),
  CAPITAL_INCREASE(12),
  OTHER_CREDIT(13),
  ENDOWMENT(14),
  DONATION(15);


  private final int value;
}
