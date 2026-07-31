package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnhancementParametersDto {

  private List<ParameterDto> enhancementTypes;

  public EnhancementParametersDto() {
    this.enhancementTypes = new ArrayList<ParameterDto>();
  }
}
