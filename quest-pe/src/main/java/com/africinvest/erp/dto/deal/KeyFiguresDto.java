package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KeyFiguresDto {

  private Long id;

  private double value;

  private DealDto deal;

  private ParameterDto keyFiguresParameter;

  public KeyFiguresDto() {
  }

  public KeyFiguresDto(double value, ParameterDto keyFiguresParameter) {
    this.value = value;
    this.keyFiguresParameter = keyFiguresParameter;
  }
}
