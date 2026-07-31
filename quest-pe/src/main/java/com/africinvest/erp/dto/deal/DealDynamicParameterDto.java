package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DealDynamicParameterDto {

  private Long id;

  private double value;

  private DealDto deal;

  private ParameterDto parameter;

  public DealDynamicParameterDto(double value, ParameterDto parameter) {
    this.value = value;
    this.parameter = parameter;
  }
}
