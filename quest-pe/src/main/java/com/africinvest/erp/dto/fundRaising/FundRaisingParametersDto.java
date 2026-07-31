package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingParametersDto {

  private List<ParameterDto> fundRaisingStatus;

  private List<OrderedParameterDto> temperature;

  private List<AfricinvestEntityDto> investors;

  private List<AfricinvestEntityDto> funds;

  public FundRaisingParametersDto() {
    this.fundRaisingStatus = new ArrayList<ParameterDto>();
    this.temperature = new ArrayList<OrderedParameterDto>();
    this.investors = new ArrayList<>();
    this.funds = new ArrayList<>();
  }
}
