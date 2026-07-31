package com.africinvest.erp.dto.financialInstrument.specificCharacteristics;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParticipatoryDto {

  private Long id;

  private String indicator;

  private String formula;

  private String period;

  private String comments;
}
