package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameVehiclesDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingDto {

  private List<ActionDto> actions;

  private String approach;

  private Double amount;

  private List<ContactNameDto> leadContacts;

  private String fundRaisingName;

  private ParameterDto fundRaisingStatus;

  private FundNameDto fundName;

  private Double high;

  private Long id;

  private InvestorNameVehiclesDto investor;

  private InvestorVehicleDto investorVehicle;

  private Double low;

  private OrderedParameterDto temperature;

  private List<AIUserDto> source;

  private List<AfricinvestEntityDto> placementAgent;

  private Long permissionLevel = 0L;

  public FundRaisingDto() {
    this.actions = new ArrayList<>();
    this.source = new ArrayList<>();
    this.leadContacts = new ArrayList<>();
    this.placementAgent = new ArrayList<>();
  }

}
