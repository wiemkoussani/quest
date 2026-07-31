package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.FundPerformance;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.FundStatusParameterDto;
import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundDto {

  private ParameterDto fundStatus;

  private FundStatusParameterDto fundStatusParameter;

  private List<AfricinvestEntityDto> acComposition;

  private String administrator;

  private Double amount;

  private String address;

  private String auditor;

  @Deprecated
  private OtherTeamDto team;

  private String capOnFundExpenses;

  private String capOnOrganisationalExpenses;

  private String crossInvestmentPolicy;

  private String capOnBrokenDealFees;

  private String coInvestmentPolicy;

  private String commitmentPeriod;

  private CurrencyDto currency;

  private String carriedInterestArrangement;

  private Date endOfCommitmentPeriodDate;

  private String endOfCommitmentPeriodText;

  private Date endOfFollowonPeriodDate;

  private String endOfFollowonPeriodText;

  // private List<FundRaisingDto> fundRaising;

  private ParameterDto fundRaisingStatus;

  private Date firstClosingDate;

  private String followOnFunds;

  private Date fundTermDate;

  private FundPerformance fundPerformance;

  private String fundTermText;

  private String fundExpenses;

  private ParameterDto fundType;

  private ParameterDto employmentRatio;

  private ParameterDto taxRatio;

  private ParameterDto offCatalogMaxEmploymentRatioParam;

  private ParameterDto freeMaxEmploymentRatioParam;

  private ParameterDto ocaMaxEmploymentRatioParam;

  private ParameterDto ocaCatalogMaxEmploymentRatioParam;

  private List<LocationDto> fundRegion;

  private String hurdleRate;

  private ParameterDto investorStatus;

  private Long id;

  private String incorporationNumber;

  private String investmentRange;

  private String investmentPeriodCriteria;

  private List<AfricinvestEntityDto> icComposition;

  private String juridiction;

  private List<AfricinvestEntityDto> keyPerson;

  private Date lastClosingDate;

  private List<AfricinvestEntityDto> legalRepresentative;

  private ParameterDto legalForm;

  private String linkToDocument;

  private String legalFormDescription;

  private String lpLgSplitPercent;

  private String legalCounsel;

  private List<AfricinvestEntityDto> managementCompany;

  private String managementFees;

  private String mgtFeesCommitmentPeriod;

  private String mgtFeesPostCommitmentPeriod;

  private String nextStep;

  private String name;

  private String offeringAndOrganizatianalExpenses;

  private List<OtherFundDto> otherFund;

  private String observations;

  private String otherActivitiesManager;

  private List<AfricinvestEntityDto> placementAgent;

  private ParameterDto probabilityOfClosing;

  private String regionDescription;

  private String riskManagement;

  private String reporting;

  private String shortName;

  private String targetCompanyProfile;

  private String timeCommitmentKeyPerson;

  private BankAccountDto bankAccount;

  private double totalCommitment;

  private Double shareValuePerUnit;

  @Deprecated
  private AIUserDto fundOwner;
  private Set<AIUserDto> fundOwners;


  private SubmittedFormDto submittedForm;

  private Date inceptionDate;

  private DocumentDto fundLogo;

  private double totalCompaniesNumber;

  private double companiesNumberInPortfolio;

  private Date constitutionDate;

  private Date afterConstitutionDate;

  private Date lastSubscriptionDate;

  private Date preLiquidationOpeningDate;

  private boolean preLiquidationOpeningDateFixed;

  private boolean autoUpdateSubFunds;

  private List<SubFundDto> subFunds = new ArrayList<>();


  public FundDto() {
    this.acComposition = new ArrayList<AfricinvestEntityDto>();
    // this.fundRaising = new ArrayList<FundRaisingDto>();
    this.fundRegion = new ArrayList<LocationDto>();
    this.icComposition = new ArrayList<AfricinvestEntityDto>();
    this.keyPerson = new ArrayList<AfricinvestEntityDto>();
    this.legalRepresentative = new ArrayList<AfricinvestEntityDto>();
    this.managementCompany = new ArrayList<AfricinvestEntityDto>();
    this.otherFund = new ArrayList<OtherFundDto>();
    this.placementAgent = new ArrayList<AfricinvestEntityDto>();
    this.fundOwners = new HashSet<>();

  }
}
