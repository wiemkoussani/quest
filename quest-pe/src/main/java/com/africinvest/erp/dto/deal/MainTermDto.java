package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MainTermDto {

  private Long id;

  private String value;

  private DealDto deal;

  private ParameterDto mainTermParameter;

  public MainTermDto() {
  }

  public MainTermDto(String value, ParameterDto mainTermParameter) {
    this.value = value;
    this.mainTermParameter = mainTermParameter;
  }
}
