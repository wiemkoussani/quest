package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class FundContactsParametersDto {

  private List<ParameterDto> contactTypes;

  private List<ContactNameDto> contacts;

  private List<AfricinvestEntityDto> employedByList;

  private List<InvestorNameDto> investors;

  public FundContactsParametersDto() {
    this.contactTypes = new ArrayList<>();
    this.contacts = new ArrayList<>();
    this.employedByList = new ArrayList<>();
    this.investors = new ArrayList<>();
  }
}
