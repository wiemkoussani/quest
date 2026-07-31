package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import com.africinvest.erp.enumerations.RankingEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InstrumentTermDto {

  private Long id;

  private String instrumentClass;
  private RankingEnum ranking;
  private String nominalValue;
  private String comments;


}
