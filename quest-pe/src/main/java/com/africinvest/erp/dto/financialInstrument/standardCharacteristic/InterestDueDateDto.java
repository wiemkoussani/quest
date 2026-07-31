package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import com.africinvest.erp.enumerations.PeriodicityEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InterestDueDateDto {

  private Long id;

  private String rateType;

  private String additionalProfitRate;

  private Double rate;

  private Date fromDate;

  private Date toDate;

  private Date nominalValue;

  private PeriodicityEnum periodicity;

  private String comments;

  private boolean withholdingTaxRateExist;

  private String withholdingTaxRate;


}
