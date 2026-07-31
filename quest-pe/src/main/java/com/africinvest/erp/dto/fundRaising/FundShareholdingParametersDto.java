package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class FundShareholdingParametersDto {

  private List<ParameterDto> closingType;

  private List<AfricinvestEntityDto> investors;

  public FundShareholdingParametersDto() {
    this.closingType = new ArrayList<>();
    this.investors = new ArrayList<>();
  }

}
