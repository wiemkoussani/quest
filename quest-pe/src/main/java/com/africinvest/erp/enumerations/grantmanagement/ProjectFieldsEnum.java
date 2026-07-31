package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ProjectFieldsEnum {
  DECLARATION_DEPOSIT_CERTIFICATE_NUMBER(7),
  NATURE_OF_INVESTMENT(9),
  SECTOR(12),
  ACTIVITY(13),
  GOVERNORATE(18),
  DELEGATION(19),
  APPROVED_INVESTMENT_COST(20),
  OCCUPATIONS_NUMBER(21),
  GRANT_AMOUNT(23),
  ACTIVITY_START_DATE(24),
  INVESTMENT_PROCESS_PROGRESS_PERCENTAGE(25);

  private final int value;
}

