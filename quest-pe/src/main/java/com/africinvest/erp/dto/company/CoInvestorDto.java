package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoInvestorDto {

  private Double amount;

  private CurrencyDto currency;

  private Long id;

  private String instrument;

  private AfricinvestEntityDto name;

  private String sourcedBy;

  private String reasonOfRejection;

  private boolean invited;

  private boolean made;

  private boolean declined;

  private ParameterDto instrumentParam;
}
