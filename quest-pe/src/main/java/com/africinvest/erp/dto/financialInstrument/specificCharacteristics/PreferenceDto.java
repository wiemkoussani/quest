package com.africinvest.erp.dto.financialInstrument.specificCharacteristics;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PreferenceDto {

  private Long id;

  private String preferentialDividends;

  private String preferentialLiquidity;

  private String otherPreferences;

  private String comments;
}
