package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.OptionTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InstrumentOptionDto {

  private Long id;

  private Date fromDate;

  private Date toDate;

  private String issuer;

  private OptionTypeEnum optionType;

  private String calculationFormula;

  private AfricinvestEntityDto optionCounterParty;


}
