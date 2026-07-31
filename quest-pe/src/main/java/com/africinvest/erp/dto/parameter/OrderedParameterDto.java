package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderedParameterDto extends ParameterDto {

  private int rank;
}
