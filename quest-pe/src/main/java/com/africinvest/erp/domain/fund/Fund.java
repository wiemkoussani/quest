package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.utils.annotations.CalculatedEntity;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@RuleEntity(customFieldScopes = SubModuleScopeEnum.FUND_PROFILE)
@CalculatedEntity(calculatedValuesClass = FundGridHistory.class)
@Getter
@Setter
public class Fund extends AfricinvestEntity implements OwnedEntity {

  @Column
  private Double amount;
  @Column
  private String auditor;
  @Column
  private String administrator;
  @ManyToOne
  @Deprecated
  private OtherTeam team;
  @Column
  private String address;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_ACCOMPOSITION", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ACCOMPOSITION_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> acComposition;
  @RuleField
  @ManyToOne
  private Currency currency;
  @Column
  private String capOnFundExpenses;
  @Column
  private String carriedInterestArrangement;
  @Column
  private String capOnOrganisationalExpenses;
  @Column
  private String capOnBrokenDealFees;
  @Column(columnDefinition = "TEXT")
  private String coInvestmentPolicy;
  @Column
  private Date creationDate;
  @Column(columnDefinition = "TEXT")
  private String crossInvestmentPolicy;
  @OneToMany(mappedBy = "fund")
  private Set<CapitalCallAndDist> capitalCallsAndDistributions;
  @OneToMany(mappedBy = "fund", fetch = FetchType.LAZY)
  private Set<FundCashflow> cashflows;
  @Column
  private String commitmentPeriod;
  @Column
  private Date endOfCommitmentPeriodDate;
  @Column
  private String endOfCommitmentPeriodText;
  @Column
  private Date endOfFollowonPeriodDate;
  @Column
  private String endOfFollowonPeriodText;
  @OneToMany(targetEntity = FundRaising.class, mappedBy = "fundName")
  private List<FundRaising> fundRaising;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter fundRaisingStatus;
  @ManyToOne
  private Parameter fundStatus;
  @ManyToOne
  private FundStatusParameter fundStatusParameter;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter fundType;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter employmentRatio;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter taxRatio;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter offCatalogMaxEmploymentRatioParam;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter freeMaxEmploymentRatioParam;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter ocaMaxEmploymentRatioParam;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter ocaCatalogMaxEmploymentRatioParam;

  @ManyToMany(targetEntity = Location.class)
  @JoinTable(name = "FUND_REGION", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "REGION_ID", referencedColumnName = "id"))
  private List<Location> fundRegion;
  @Column
  private Date firstClosingDate;
  @OneToMany(mappedBy = "fund")
  private List<FundContacts> fundContacts;
  @Column(columnDefinition = "TEXT")
  private String fundExpenses;
  @Column(columnDefinition = "TEXT")
  private String followOnFunds;
  @Column
  private Date fundTermDate;
  @Column
  private String fundTermText;
  @Column
  private String hurdleRate;
  @Column(columnDefinition = "TEXT")
  private String investmentRange;
  @Column
  private String investmentPeriodCriteria;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investorStatus;
  @Column
  private String incorporationNumber;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_ICCOMPOSITION", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ICCOMPOSITION_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> icComposition;
  @Column
  private String juridiction;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_KEYPERSON", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "KEYPERSON_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> keyPerson;
  @Column
  private Date lastClosingDate;
  @Column
  private Date constitutionDate;
  @Column
  private Date afterConstitutionDate;
  @Column
  private Date lastSubscriptionDate;
  @Column
  private Date preLiquidationOpeningDate;
  @Column
  private String legalCounsel;
  @Column
  private String lpLgSplitPercent;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter legalForm;
  @Column
  private String linkToDocument;
  @Column
  private String legalFormDescription;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_LEGALREPRESENTATIVE", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "LEGALREPRESENTATIVE_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> legalRepresentative;
  @RuleField(entityTypes = {Company.class})
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_MANAGEMENTCOMPANY", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MANAGEMENTCOMPANY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> managementCompany;
  @Column
  private String managementFees;
  @Column
  private String mgtFeesCommitmentPeriod;
  @Column
  private String mgtFeesPostCommitmentPeriod;
  @Column
  private String name;
  @Column
  private String nextStep;
  @OneToMany(targetEntity = OtherFund.class, mappedBy = "principalFund")
  private Set<OtherFund> otherFund;
  @Column(columnDefinition = "TEXT")
  private String observations;
  @Column(columnDefinition = "TEXT")
  private String otherActivitiesManager;
  @Column
  private String offeringAndOrganizatianalExpenses;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_PLACEMENTAGENT", joinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PLACEMENTAGENT_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> placementAgent;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter probabilityOfClosing;
  @Column
  private String reporting;
  @Column(columnDefinition = "TEXT")
  private String regionDescription;
  @Column(columnDefinition = "TEXT")
  private String riskManagement;
  @Column
  private String shortName;
  @OneToMany(mappedBy = "fund", fetch = FetchType.LAZY)
  private Set<FundShareholding> shareholders;
  @Column(columnDefinition = "TEXT")
  private String targetCompanyProfile;
  @Column(columnDefinition = "TEXT")
  private String timeCommitmentKeyPerson;
  @Column
  private Double totalCommitment = 0d;
  @OneToMany(mappedBy = "fund")
  private List<ValuationHistory> valuations;
  @ManyToOne
  private BankAccount bankAccount;
  @Column
  private Double shareValuePerUnit;
  @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
  private DynamicFundTeam dynamicTeam;
  @Deprecated
  @ManyToOne
  private AIUser fundOwner;
  @RuleField(alertRoleField = true)
  @FollowsRule
  @ManyToMany
  private Set<AIUser> fundOwners;
  @Column(columnDefinition = "boolean default false")
  private boolean global;
  @OneToOne
  private SubmittedForm submittedForm;
  @Column
  private boolean auditField = false;
  @Column
  private Date inceptionDate;
  @OneToOne(fetch = FetchType.LAZY)
  private Document fundLogo;
  @NotAudited
  @OneToMany(mappedBy = "fund", cascade = CascadeType.REMOVE)
  private Set<FundGridHistory> fundGridHistories;

  @OneToMany(mappedBy = "fund")
  private List<SubFund> subFunds = new ArrayList<>();

  private boolean preLiquidationOpeningDateFixed;

  @Column(name = "autoUpdateSubFunds", columnDefinition = "boolean default true")
  private boolean autoUpdateSubFunds;


  public Fund(Long id) {
    this.id = id;
  }


  public Fund() {
    this.acComposition = new HashSet<>();
    this.capitalCallsAndDistributions = new HashSet<CapitalCallAndDist>();
    this.cashflows = new HashSet<FundCashflow>();
    this.fundRaising = new ArrayList<FundRaising>();
    this.fundRegion = new ArrayList<Location>();
    this.icComposition = new HashSet<>();
    this.keyPerson = new ArrayList<AfricinvestEntity>();
    this.legalRepresentative = new ArrayList<AfricinvestEntity>();
    this.managementCompany = new HashSet<>();
    this.otherFund = new HashSet<OtherFund>();
    this.shareholders = new HashSet<FundShareholding>();
    this.valuations = new ArrayList<ValuationHistory>();
    this.placementAgent = new ArrayList<AfricinvestEntity>();
    this.fundContacts = new ArrayList<FundContacts>();
    this.fundOwners = new HashSet<>();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (fundOwners != null) {
      owners.addAll(fundOwners);
    }
    return owners;
  }
}
