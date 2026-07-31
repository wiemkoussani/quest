package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorFilterDto {

  private List<ParameterDto> categories;

  private List<LocationDto> locations;

  private List<InvestorStatusEnum> status;

  private Long ruleId;

  private boolean applyAccessRights = true;


  public InvestorFilterDto() {
    this.categories = new ArrayList<>();
    this.locations = new ArrayList<>();
    this.status = new ArrayList<>();
  }

}
