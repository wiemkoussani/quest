package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import java.util.ArrayList;
import java.util.List;

import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundContactsDto {

  private List<ContactNameDto> acMember;

  private List<ContactNameDto> administration;

  private List<ContactNameDto> capitalCalls;

  private FundNameDto fund;

  private List<ContactNameDto> fundRaising;

  private Long id;

  private InvestorNameDto investor;

  private InvestorVehicleDto investorVehicle;

  private List<ContactNameDto> monitoring;

  private List<ContactNameDto> proxyAcMember;

  private List<ContactNameDto> signatory;

  private List<ContactNameDto> legal;

  public FundContactsDto() {
    this.acMember = new ArrayList<>();
    this.administration = new ArrayList<>();
    this.capitalCalls = new ArrayList<>();
    this.fundRaising = new ArrayList<>();
    this.monitoring = new ArrayList<>();
    this.proxyAcMember = new ArrayList<>();
    this.signatory = new ArrayList<>();
    this.legal = new ArrayList<>();

  }
}
