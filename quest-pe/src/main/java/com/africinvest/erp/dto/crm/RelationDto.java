package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.fund.FundNameDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RelationDto {

  private Long id;

  private ParameterDto role;

  private ParameterDto type;

  private AfricinvestEntityDto name;

  private String description;

  private FundNameDto fund;
}
