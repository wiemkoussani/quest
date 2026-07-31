package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PromoterFieldsEnum {
  FULLNAME(1),
  NATIONALITY(2),
  CINPASSPORT(3),
  ADDRESS(4),
  PHONE(5);

  private final int value;
  }
