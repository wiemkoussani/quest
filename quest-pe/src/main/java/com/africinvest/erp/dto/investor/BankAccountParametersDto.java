package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.fundRaising.FundRaisingInvestorDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountParametersDto {

  private List<FundRaisingInvestorDto> fundRaisings;

  public BankAccountParametersDto() {
    this.fundRaisings = new ArrayList<FundRaisingInvestorDto>();
  }

}
