package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class FundNameDto {

  private Long id;

  private String name;

  private String shortName;

  private String Currency;

  private List<SubFundDto> subFunds = new ArrayList<>();
}
