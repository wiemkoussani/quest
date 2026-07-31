package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholderParametersDto {

  private List<ParameterDto> types;

  public ShareholderParametersDto() {
    this.types = new ArrayList<ParameterDto>();
  }
}
