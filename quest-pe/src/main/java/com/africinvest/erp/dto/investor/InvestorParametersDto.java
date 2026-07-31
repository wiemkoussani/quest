package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingInvestorDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InvestorParametersDto {

  private List<AfricinvestEntityDto> activityOwner;

  private List<ParameterDto> activityType;

  private List<ContactNameDto> contacts;

  private List<ContactNameDto> externalParticipants;

  private List<FundNameDto> funds;

  private List<FundRaisingInvestorDto> fundRaisings;

  private List<ParameterDto> fundRaisingStatus;

  private List<ParameterDto> investorCategory;

  private List<ParameterDto> investorStatus;

  private List<AIUserDto> internalParticipants;

  private List<ParameterDto> probabilityOfClosing;

  private List<ParameterDto> relationRole;

  private List<ParameterDto> relationType;

  private List<RegionDto> regions;

  private List<AfricinvestEntityDto> relatedTo;

  private List<AfricinvestEntityDto> relationsNamesList;

  private List<InvestorVehicleDto> vehicles;

  private List<ParameterDto> vehicleType;

  public InvestorParametersDto() {
    this.activityOwner = new ArrayList<AfricinvestEntityDto>();
    this.activityType = new ArrayList<ParameterDto>();

    this.contacts = new ArrayList<ContactNameDto>();
    this.externalParticipants = new ArrayList<ContactNameDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.investorCategory = new ArrayList<ParameterDto>();
    this.investorStatus = new ArrayList<ParameterDto>();
    this.internalParticipants = new ArrayList<AIUserDto>();
    this.probabilityOfClosing = new ArrayList<ParameterDto>();
    this.regions = new ArrayList<RegionDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
    this.relationsNamesList = new ArrayList<AfricinvestEntityDto>();
    this.vehicles = new ArrayList<InvestorVehicleDto>();
    this.vehicleType = new ArrayList<ParameterDto>();

  }
}
