package com.africinvest.erp.dto.investor;

import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.views.CountryView;
import com.africinvest.erp.views.InvestorView.AddressInvestorView;
import com.africinvest.erp.views.InvestorView.AfricinvestEntitySummaryView;
import com.africinvest.erp.views.LocationView;
import com.africinvest.erp.views.ParameterView;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorViewDto {

  private String adress;

  private AfricinvestEntitySummaryView investorEntity;

  private String about;

  private ParameterView category;

  private List<CountryView> countries;

  private Long id;

  private String shortName;

  private InvestorStatusEnum status;

  private AddressInvestorView fullAddress;

  public InvestorViewDto() {
    this.countries = new ArrayList<>();
  }

}
