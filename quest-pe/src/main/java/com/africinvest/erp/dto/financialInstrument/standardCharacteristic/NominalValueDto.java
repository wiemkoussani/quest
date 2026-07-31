package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NominalValueDto {

  private Long id;

  private Date fromDate;

  private Date toDate;

  private String nominalValue;

  private String valueShare;

  private String comments;


}
