package com.africinvest.erp.dto.financialInstrument.specificCharacteristics;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConvertibleDto {

  private Long id;

  private String convertibilityPeriod;

  private String convertibilityTo;

  private String convertibilityFormula;

  private String comments;
}
