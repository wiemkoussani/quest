package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;


import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GrantCharacteristicsDto {


  private Long id;

  private Date fromDate;

  private Date toDate;

  private String instalment;

  private String milestones;

  private String comments;


}
