package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorNameVehiclesDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Simplified DTO for displaying a single fundraising opportunity.
 * Contains only the essential properties requested for agent display.
 */
@Getter
@Setter
public class FundRaisingOpportunityDto {

  // Basic Information
  private Long id;
  private String fundRaisingName;

  // Investor Information (Required field)
  private InvestorNameVehiclesDto investor;

  // Investor Vehicle
  private InvestorVehicleDto investorVehicle;

  // Status and Temperature (Required field)
  private ParameterDto fundRaisingStatus;
  private OrderedParameterDto temperature;

  // Leads and Contacts
  private List<AIUserDto> internalLeads;
  private List<ContactNameDto> leadContacts;

  // Placement Agent
  private List<AfricinvestEntityDto> placementAgent;

  // Amount Information (Required fields)
  private Double amount;
  private Double high;
  private Double low;

  public FundRaisingOpportunityDto() {
    this.internalLeads = new ArrayList<>();
    this.leadContacts = new ArrayList<>();
    this.placementAgent = new ArrayList<>();
  }
}
