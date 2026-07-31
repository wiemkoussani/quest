package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorContactParametersDto {

  private List<ContactNameDto> contacts;

  private List<FundNameDto> funds;

  public InvestorContactParametersDto() {
    this.contacts = new ArrayList<ContactNameDto>();
    this.funds = new ArrayList<FundNameDto>();
  }

}
