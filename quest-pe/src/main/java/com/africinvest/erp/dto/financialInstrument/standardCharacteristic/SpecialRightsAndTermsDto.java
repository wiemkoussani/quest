package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SpecialRightsAndTermsDto {

  private Long id;

  private String specialRightType;
  private String specialRightComment;

  private String specialTermType;
  private String specialTermComment;


}
