package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskRatingParametersDto {

  private List<ParameterDto> levels;

  public RiskRatingParametersDto() {
    this.levels = new ArrayList<ParameterDto>();
  }
}
