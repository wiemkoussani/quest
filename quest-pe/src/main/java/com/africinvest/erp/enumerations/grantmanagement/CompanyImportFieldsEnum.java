package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CompanyImportFieldsEnum {

  COMPANY_NAME(10),
  LEGAL_FORM(11),
  UNIQUE_IDENTIFIER(14),
  ISSUANCE_DATE(15),
  RIB(16),
  ADDRESS(17);

  private final int value;
}
