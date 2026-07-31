package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorGridDto {

  private String adress;
  
  private AfricinvestEntityDto investorEntity;

  private String about;

  private ParameterDto category;

  private List<LocationDto> countries;

  private Long id;

  private String shortName;

  private InvestorStatusEnum status;

  private AddressDto fullAddress;

  public InvestorGridDto() {
    this.countries = new ArrayList<>();
  }

}
