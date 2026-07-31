package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealParameters {

  private List<CurrencyDto> currencies;

  private List<ParameterDto> dealQualities;

  private List<FundNameDto> investmentEntities;

  private List<ParameterDto> investmentTypes;

  private List<ParameterDto> operationTypes;

  private List<OfficeDto> offices;

  private List<OrderedParameterDto> hotDeal;

  private List<ParameterDto> sourceTypes;

  private List<ParameterDto> subStatus;

  private List<SPVNameDto> spvs;

  private List<AIUserDto> aiUsers;

  public DealParameters() {
    this.currencies = new ArrayList<CurrencyDto>();
    this.dealQualities = new ArrayList<ParameterDto>();
    this.investmentEntities = new ArrayList<FundNameDto>();
    this.investmentTypes = new ArrayList<ParameterDto>();
    this.operationTypes = new ArrayList<ParameterDto>();
    this.offices = new ArrayList<OfficeDto>();
    this.hotDeal = new ArrayList<OrderedParameterDto>();
    this.sourceTypes = new ArrayList<ParameterDto>();
    this.subStatus = new ArrayList<ParameterDto>();
    this.spvs = new ArrayList<SPVNameDto>();
    this.aiUsers = new ArrayList<AIUserDto>();
  }
}
