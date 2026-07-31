package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealCompanyOverviewDto {

  private Long id;

  private DealStatusEnum dealStatus;

  private StatusDto dealStatusDto;

  private InvestmentTypeDto investmentType;

  private LocationDto country;

  private List<DealNameDto> deals;

  private List<DealGridDto> followOnDeals;

  private CompanyDynamicStatusEnum status;

  private boolean enabledFollowOn;

  private List<StakeholderDto> stakeholders;

  // not found
  private FollowOnDealDto followOnDeal;
  // not found
  private boolean hasFollowOn;

  private FundNameDto fund;

  private List<FundNameDto> cofunds;
  /**
   * new dtos
   **/
  private OverviewCompanyProfileDto companyProfile;
  private OverviewMainTermsDto overviewMainTerms;
  private DealInfoDto dealInfo;
  private OverviewIcApprovalDto overviewIcApproval;
  private CompanySizeDto companySize;
  private MultiplesDto multiples;
  private MainInformationsDto mainInformations;
  private CashInOutDto cashInOut;
  private OverviewCompanykeyDateDto overviewCompanykeys;
  @Deprecated
  private Double ticketSizeLCY;

    /*private Set<AfricinvestEntityDto> contacts;

    private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();*/

  private SubmittedFormDto submittedForm;


  /**
   *
   **/

  public DealCompanyOverviewDto() {
    this.deals = new ArrayList<DealNameDto>();
    this.followOnDeals = new ArrayList<DealGridDto>();
    this.stakeholders = new ArrayList<StakeholderDto>();
    this.companyProfile = new OverviewCompanyProfileDto();
    this.overviewMainTerms = new OverviewMainTermsDto();
    this.dealInfo = new DealInfoDto();
    this.companySize = new CompanySizeDto();
    this.multiples = new MultiplesDto();
    this.mainInformations = new MainInformationsDto();
    this.cashInOut = new CashInOutDto();
  }


}
