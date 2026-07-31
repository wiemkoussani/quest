package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorRelationParametesDto {

  private List<FundNameDto> funds;

  private List<ParameterDto> relationRole;

  private List<ParameterDto> relationType;

  public InvestorRelationParametesDto() {
    this.funds = new ArrayList<FundNameDto>();
    this.relationRole = new ArrayList<ParameterDto>();
    this.relationType = new ArrayList<ParameterDto>();
  }
}
