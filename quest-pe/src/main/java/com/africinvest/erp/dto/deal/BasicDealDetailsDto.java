package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.workflow.DynamicLifeCycleDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BasicDealDetailsDto {

  private FundNameDto cofund;

  private List<FundNameDto> cofunds;

  private CompanyNameDto company;

  private boolean dead;

  private StatusDto dealStatus;

  private FundNameDto fund;

  private FollowOnDealDto followOnDeal;

  private boolean hasFollowOn;

  private Long id;

  private InvestmentTypeDto investmentType;

  private boolean onHold;

  private String reasonOfRejection;

  private StatusDto requestedStatus;

  private List<StatusDto> nextStatusList;

  private DynamicLifeCycleDto dynamicLifeCycle;

  private boolean isInPortfolio;

  private boolean isCoInvForkStatus;

  public BasicDealDetailsDto() {
    this.nextStatusList = new ArrayList<>();
  }

  public void addNextStatus(StatusDto nextStatus) {
    this.nextStatusList.add(nextStatus);
  }

  public void addAllNextStatus(List<StatusDto> nextStatusList) {
    this.nextStatusList.addAll(nextStatusList);
  }
}
