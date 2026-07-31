package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EventDto {

  private List<DocumentDto> documents;

  private ParameterDto eventType;

  private Date endDate;

  private String eventName;

  private List<LocationDto> eventLocations;

  private List<FundNameDto> funds;

  private Long id;

  private Date startDate;

  private List<AfricinvestEntityDto> targetInvestors;

  private List<AIUserDto> users = new ArrayList<AIUserDto>();

  private Long permissionLevel = 0L;

  public EventDto() {
    this.documents = new ArrayList<DocumentDto>();
    this.eventLocations = new ArrayList<LocationDto>();
    this.targetInvestors = new ArrayList<AfricinvestEntityDto>();
    this.funds = new ArrayList<FundNameDto>();
  }
}
