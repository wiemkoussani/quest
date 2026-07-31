package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorVehicleGridDto extends InvestorGridDto {

  private AfricinvestEntityDto parentInvestor;

  private String name;

  private ParameterDto type;
  private List<AddressDto> addresses = new ArrayList<>();


  public InvestorVehicleGridDto() {
    super();
  }
}
