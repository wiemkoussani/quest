package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConversionTermsDto {

  private Long id;

  private String comments;

  private List<String> terms;

}
