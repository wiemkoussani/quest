package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorVehicleFilterDto {

  private List<ParameterDto> types;

  private List<LocationDto> locations;

  private List<AfricinvestEntityDto> parentInvestors;

  private Long ruleId;

  private boolean applyAccessRights = true;

}
