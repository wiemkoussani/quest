package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealSourceDto {

  private Long id;

  private AfricinvestEntityDto source;

  private ParameterDto sourceType;
}
