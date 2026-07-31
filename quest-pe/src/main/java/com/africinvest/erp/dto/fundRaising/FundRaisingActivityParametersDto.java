package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.EmailDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingActivityParametersDto {

  private List<ParameterDto> activityTypes;

  private List<AfricinvestEntityDto> activityOwnersList;

  private List<EmailDto> externalParticipantsList;

  private List<FundNameDto> funds;

  private List<EmailDto> internalParticipantsList;

  private List<InvestorNameDto> investors;

  private List<AfricinvestEntityDto> relatedToList;

  public FundRaisingActivityParametersDto() {
    this.activityTypes = new ArrayList<ParameterDto>();
    this.activityOwnersList = new ArrayList<AfricinvestEntityDto>();
    this.externalParticipantsList = new ArrayList<EmailDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.internalParticipantsList = new ArrayList<EmailDto>();
    this.investors = new ArrayList<InvestorNameDto>();
    this.relatedToList = new ArrayList<AfricinvestEntityDto>();
  }
}
