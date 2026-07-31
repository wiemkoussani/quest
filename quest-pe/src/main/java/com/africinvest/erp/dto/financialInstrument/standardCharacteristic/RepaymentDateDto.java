package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import com.africinvest.erp.enumerations.AmortizationTypeEnum;
import com.africinvest.erp.enumerations.PeriodicityEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RepaymentDateDto {

  private Long id;

  private AmortizationTypeEnum amortizationType;

  private PeriodicityEnum periodicityEnum;

  private Date fromDate;

  private Date toDate;

  private Date gracePeriodFromDate;

  private Date gracePeriodToDate;

  private String comments;

  private String kpi;

  private String specifyCriteria;



}
