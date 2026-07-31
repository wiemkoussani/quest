package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InvestorVehicleDto extends InvestorDto {

  private Long id;

  private AfricinvestEntityDto parentInvestor;

  private String name;

  private ParameterDto type;
  private List<AIUserDto> owners;

  public InvestorVehicleDto() {
    super();
    owners = new ArrayList<>();
  }
}
