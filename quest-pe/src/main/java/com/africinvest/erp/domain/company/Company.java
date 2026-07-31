package com.africinvest.erp.domain.company;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.shareholding.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.utils.annotations.*;
import jakarta.persistence.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JoinFormula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@RuleEntity(converter = @EntityConverter(converterClass = CompanyMapper.class,
    converterFunctionName = "companyToCompanySummaryGridDto"),
    customFieldScopes = SubModuleScopeEnum.COMPANY_PROFILE)
@Entity
@Audited
@Getter
@Setter
public class Company extends AfricinvestEntity implements ShareholdingEntity, OwnedEntity {

  @OneToMany(targetEntity = ESGActionPlan.class, mappedBy = "company")
  public List<ESGActionPlan> actionPlans;
  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(targetEntity = CoInvestor.class, mappedBy = "company")
  public Set<CoInvestor> coInvestors;
  @OneToMany(mappedBy = "validateCompany")
  @NotAudited
  List<CompanyOpportunity> companyOpportunities = new ArrayList<>();
  @RuleField
  @Column
  private boolean active;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter africinvestSector;
  @OneToMany(targetEntity = Action.class, mappedBy = "company")
  private List<Action> actions;
  @OneToMany(targetEntity = Activity.class, mappedBy = "company")
  private List<Activity> activities;
  /*@OneToMany(targetEntity = Alert.class, mappedBy = "company")
  private List<Alert> alerts;*/
  @OneToMany(targetEntity = Affiliate.class, mappedBy = "company")
  private Set<Affiliate> affiliates;
  @Column
  private String address;
  @Column
  private String alias;
  @Column
  private Integer asOfYear;
  @Column
  private String anticipatedOwnership;
  @Column(columnDefinition = "TEXT")
  private String businessDescription;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter businessModelType;
  @RuleField
  @EnumField(useDefault = false, EnumStringValues = {"DEAL", "INVESTOR", "OTHER"}, values = {"Deal", "Investor", "Other"})
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityCategoryEnum category;

  @NotAudited
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinFormula("(SELECT i.id FROM investor i WHERE i.investorEntity_id = id)")
  private Investor investor;

  @FollowsRule
  @RuleField(entityName = "address")
  @OneToOne(cascade = {CascadeType.ALL})
  private Address fullAddress;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter type;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter oldOtherCompanyType;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CompanyStatusEnum companyStatus;
  @OneToMany(targetEntity = CommitteMembership.class, mappedBy = "company")
  private List<CommitteMembership> commiteMembers;
  @OneToMany(targetEntity = CommitteeMember.class, mappedBy = "company", fetch = FetchType.LAZY)
  private List<CommitteeMember> committeeMembers;
  @ManyToMany(targetEntity = Location.class)
  @JoinTable(name = "COMPANIES_OPERATION_COUNTRIES", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<Location> countriesOfOperations = new ArrayList<Location>();
  @ManyToMany(fetch = FetchType.LAZY, targetEntity = LocationParticipation.class)
  @JoinTable(name = "COMPANIES_OPERATION_COUNTRIES_PARTICIPATION", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<LocationParticipation> countriesParticipationOfOperations;
  @ManyToOne(fetch = FetchType.LAZY)
  private Currency financialsCurrency;
  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency;
  @Deprecated
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Location country;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Location governorate;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Location delegation;
  @OneToMany(targetEntity = Document.class, mappedBy = "company")
  private List<Document> documents;
  @OneToOne(fetch = FetchType.LAZY)
  private Document companyLogo;
  @OneToMany
  private List<Document> legalFiles;
  @OneToMany(targetEntity = Document.class, mappedBy = "esgCompany")
  private List<Document> esgDocuments;
  @Column
  private Date dateOfStartOfActivity;
  @Column
  private Integer yearOfStartOfActivity;
  @Column
  private Date investmentDate;
  @Column
  private Date exitValoDate;
  @OneToMany(targetEntity = Deal.class, mappedBy = "company")
  @NotAudited
  private List<Deal> deals;
  @Column
  private Double ebitda;
  @OneToOne(targetEntity = ExitOutlook.class, fetch = FetchType.LAZY)
  private ExitOutlook exitOutlook;
  @OneToMany(targetEntity = MetricConfiguration.class, mappedBy = "company")
  private List<MetricConfiguration> metricConfigurations;
  @OneToOne(targetEntity = MetricConfiguration.class, fetch = FetchType.LAZY)
  private MetricConfiguration entryMetricConfiguration;
  // @OneToMany(mappedBy = "company")
  // private List<RoleBasedAccessConfiguration> roleBasedAccessConfiguration;
  @Column
  private Double equity;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter eAndgCategory;
  @Column
  private Boolean femaleLed;
  @OneToMany(orphanRemoval = true, mappedBy = "company")
  private List<Financial> financials;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter financialESGSector;
  @DiffIgnore
  @OneToOne(targetEntity = FicheESG.class, fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  private FicheESG ficheESG;
  @Column
  private Date identificationDate;
  @Column
  private Integer identificationYear;
  @OneToMany(orphanRemoval = true, mappedBy = "company")
  private List<ImpactData> impacts;
  @Column
  private Date incorporationDate;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter legalForm;
  @Column
  private String otherLegalForm;
  @OneToMany(targetEntity = Meeting.class, mappedBy = "company")
  private List<Meeting> meetings;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter monitoringCategory;
  @Column
  private Double netIncome;
  @Column
  private Double netEquity;
  @Column
  private String name;
  @Column
  private String dropboxLink;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Office office;
  @TypeIs(classes = {Company.class})
  @RuleField(entityTypes = {Company.class})
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity parentGroup;
  @Deprecated
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity auditors;
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "COMPANY_AUDITORS", joinColumns = @JoinColumn(name = "Company_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "auditorsList_id", referencedColumnName = "id"))
  private Set<AfricinvestEntity> auditorsList;

  @Deprecated
  @OneToMany(targetEntity = Receivable.class, mappedBy = "company")
  private List<Receivable> receivable;

  @Column
  private String shortName;
  @Column
  private String phone;
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter status;
  @RuleField(name = "Sector (GICS)", entityTypes = {Sector.class})
  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANIES_SECTORS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_ID", referencedColumnName = "id"))
  private List<GICS> sectors;
  //@RuleField(operators = {"equal", "notEqual"})
  @ManyToMany(fetch = FetchType.LAZY, targetEntity = GICSParticipation.class)
  @JoinTable(name = "COMPANIES_SECTORS_PARTICIPATION", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_PARTICIPATION_ID", referencedColumnName = "id"))
  private List<GICSParticipation> sectorsParticipation;
  @OneToMany(targetEntity = Shareholding.class, mappedBy = "company", fetch = FetchType.LAZY)
  private Set<Shareholding> shareholdings;
  @OneToMany(targetEntity = Document.class, mappedBy = "shareholdingCompany", fetch = FetchType.LAZY)
  private List<Document> shareholdingDocuments;
  @OneToMany(targetEntity = Document.class, mappedBy = "affiliateCompany", fetch = FetchType.LAZY)
  private List<Document> affiliateDocuments;
  @Column
  private Double turnover;
  @Column
  private Double totalAssets;
  @Column
  private Long totalNumberOfShares;
  @Column
  private Boolean youthLed;
  @Column
  private String website;
  @Column(columnDefinition = "TEXT")
  private String shareholdingText;
  @Column
  private Long numberOfEmployees;
  @Column
  private Double netDebt;
  @Column(columnDefinition = "TEXT")
  private String KeyStakeholders;
  @Column
  private Double equityCapitalAtTheBoardOfTheDirector;
  @Column
  private Double numberOfBoardSeats;
  @Column
  private Date expectedInvestmentDate;
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity equityCapitalRepresentative;
  @Column
  private Double shareholdingPercentage;
  @OneToOne(targetEntity = ShareholdingStats.class, fetch = FetchType.LAZY)
  private ShareholdingStats shareholdingStats;
  @RuleField(name = "Status")
  @EnumField(useDefault = false, EnumStringValues = {"IDENTIFIED", "PIPELINE", "IN_PORTFOLIO", "EXITED"}, values = {"Identified",
      "Pipeline", "In Portfolio", "Exited"})
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CompanyDynamicStatusEnum dynamicCompanyStatus;
  @Column(columnDefinition = "TEXT")
  private String description;
  @RuleField(name = "Primary Sector", entityTypes = {Sector.class})
  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANY_SECTORS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
  private List<GICS> companySector;
  @RuleField(name = "Secondary Sector", entityTypes = {GroupIndustry.class})
  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANIES_INDUSTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
  private List<GICS> companyGroupIndustry;
  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANIES_SUB_INDUSTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SUB_INDUSTRY_ID", referencedColumnName = "id"))
  private List<GICS> companyIndustry;
  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANIES_SUB_INDUSTRIES", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SUB_INDUSTRIES_ID", referencedColumnName = "id"))
  private List<GICS> companySubIndustry;
  @OneToOne(mappedBy = "company")
  private Capitalization capitalization;
  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(targetEntity = CompanyKeyDate.class, mappedBy = "company")
  private List<CompanyKeyDate> companyKeyDates = new ArrayList<CompanyKeyDate>();/*configurable field*/
  @OneToMany(targetEntity = OtherCompanyParameter.class, mappedBy = "company")
  private List<OtherCompanyParameter> otherCompanyParameters = new ArrayList<OtherCompanyParameter>();
  @OneToMany(targetEntity = ContactInfo.class)
  private List<ContactInfo> info;
  @OneToMany
  private List<SpecificMetricMeta> specificMetricMetaList;
  @OneToOne(fetch = FetchType.LAZY) //TODO Omar
  private Template specificTemplate;
  private String smeMfi;
  @ManyToOne
  @Deprecated
  private AIUser companyOwner;

  @RuleField(alertRoleField = true)
  @FollowsRule
  @ManyToMany
  private Set<AIUser> companyOwners;

  @OneToMany(targetEntity = CompanyCustomIndicator.class, mappedBy = "company")
  private List<CompanyCustomIndicator> customIndicators;
  @Embedded
  @NotAudited
  private SpreadsheetConfiguration spreadsheetConfiguration;
  @Column(columnDefinition = "boolean default false")
  private boolean confidential;
  @ManyToMany
  @JoinTable(
      name = "Company_AfricinvestEntity",
      joinColumns = @JoinColumn(name = "Company_id"),
      inverseJoinColumns = @JoinColumn(name = "contacts_id")
  )
  @Audited
  private Set<AfricinvestEntity> contacts;
  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "CompanyTags", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> tags;
  @OneToOne
  private SubmittedForm submittedForm;
  private Boolean holdingCompany;
  private Boolean subsidiaryOfHoldingCompany;
  private String holdingCompanyLicenceType;
  @Column
  private Double revenue;
  @Column
  private Double salaries;
  @Column
  private Date closingDate;
  @Column
  private Boolean closingDateDisabled;
  @Column
  private Boolean auditField = false;
  @Column
  private String rib;

  @Column(unique = true)
  private String uniqueIdentifier;
  @Column
  private Date issuanceDate;


  @Column
  private Long predominantPrimarySectorId;

  @Column
  private Long predominantSecondarySectorId;

  @Column(columnDefinition = "boolean default false")
  private boolean hasGrant;

  public Company() {
    this.active = true;
    this.dynamicCompanyStatus = CompanyDynamicStatusEnum.NONE;
    this.actions = new ArrayList<Action>();
    this.activities = new ArrayList<Activity>();
    this.actionPlans = new ArrayList<ESGActionPlan>();
    this.affiliates = new HashSet<Affiliate>();
    //this.alerts = new ArrayList<Alert>();
    this.commiteMembers = new ArrayList<CommitteMembership>();
    this.committeeMembers = new ArrayList<CommitteeMember>();
    this.documents = new ArrayList<Document>();
    this.legalFiles = new ArrayList<Document>();
    this.deals = new ArrayList<Deal>();
    this.financials = new ArrayList<Financial>();
    this.impacts = new ArrayList<ImpactData>();
    this.meetings = new ArrayList<Meeting>();
    this.receivable = new ArrayList<Receivable>();
    this.sectors = new ArrayList<GICS>();
    this.sectorsParticipation = new ArrayList<GICSParticipation>();
    this.shareholdings = new HashSet<Shareholding>();
    this.shareholdingDocuments = new ArrayList<Document>();
    this.affiliateDocuments = new ArrayList<Document>();
    this.companySector = new ArrayList<GICS>();
    this.companyGroupIndustry = new ArrayList<GICS>();
    this.companyIndustry = new ArrayList<GICS>();
    this.companySubIndustry = new ArrayList<GICS>();
    this.info = new ArrayList<ContactInfo>();
    this.customIndicators = new ArrayList<CompanyCustomIndicator>();
    this.specificMetricMetaList = new ArrayList<>();
    this.tags = new HashSet<AfricinvestEntitySummary>();
    this.companyOwners = new HashSet<>();
  }

  public Company(Long id, String name, boolean active, AfricinvestEntityCategoryEnum category,
      Address fullAddress, Parameter type, AfricinvestEntity parentGroup, List<ContactInfo> info,
      AIUser companyOwner) {
    this.id = id;
    this.name = name;
    this.shortName = name;
    this.active = active;
    this.category = category;
    this.fullAddress = fullAddress;
    this.type = type;
    this.parentGroup = parentGroup;
    this.companyOwner = companyOwner;
    this.dynamicCompanyStatus = CompanyDynamicStatusEnum.NONE;
    this.actions = new ArrayList<Action>();
    this.activities = new ArrayList<Activity>();
    this.actionPlans = new ArrayList<ESGActionPlan>();
    this.affiliates = new HashSet<Affiliate>();
    this.commiteMembers = new ArrayList<CommitteMembership>();
    this.committeeMembers = new ArrayList<CommitteeMember>();
    this.documents = new ArrayList<Document>();
    this.legalFiles = new ArrayList<Document>();
    this.deals = new ArrayList<Deal>();
    this.financials = new ArrayList<Financial>();
    this.impacts = new ArrayList<ImpactData>();
    this.meetings = new ArrayList<Meeting>();
    this.receivable = new ArrayList<Receivable>();
    this.sectors = new ArrayList<GICS>();
    this.sectorsParticipation = new ArrayList<GICSParticipation>();
    this.shareholdings = new HashSet<Shareholding>();
    this.shareholdingDocuments = new ArrayList<Document>();
    this.affiliateDocuments = new ArrayList<Document>();
    this.companySector = new ArrayList<GICS>();
    this.companyGroupIndustry = new ArrayList<GICS>();
    this.companyIndustry = new ArrayList<GICS>();
    this.companySubIndustry = new ArrayList<GICS>();
    this.info = info;
    this.customIndicators = new ArrayList<CompanyCustomIndicator>();
    this.specificMetricMetaList = new ArrayList<>();
    this.tags = new HashSet<AfricinvestEntitySummary>();
  }

  public Company(Long id, String name, String shortName, AfricinvestEntityCategoryEnum category) {
    this.id = id;
    this.name = name;
    this.shortName = shortName;
    this.category = category;
  }

  public Company(Long id, List<ESGActionPlan> actionPlans, Set<Affiliate> affiliates,
      List<CommitteMembership> commiteMembers, List<Deal> deals,
      AfricinvestEntity parentGroup, Set<Shareholding> shareholdings,
      Set<AfricinvestEntity> contacts) {
    this.id = id;
    this.actionPlans = actionPlans;
    this.affiliates = affiliates;
    this.commiteMembers = commiteMembers;
    this.deals = deals;
    this.parentGroup = parentGroup;
    this.shareholdings = shareholdings;
    this.contacts = contacts;
  }

  @Override
  public String toString() {
    // TODO Auto-generated method stub
    return super.getId().toString();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Company company) {
      if (super.getId() == company.getId()) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @PostLoad
  public void extractDayAndMonthAndEnable() {
    if (this.closingDate == null) {
      SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
      try {
        this.closingDate = format.parse("31/12/2000 12:00:00");
      } catch (ParseException e) {
        Logger logger = LoggerFactory.getLogger(getClass());
        logger.error("Failed to parse default closing date", e);
      }
    }
    if (this.closingDateDisabled == null) {
      this.closingDateDisabled = false;
    }
  }

  public SpecificMetricMeta getMetaByCategoryId(String categoryLabel) {
    return this.getSpecificMetricMetaList().stream()
        .filter(specific -> specific.getCategoryParam().getValue().equals(categoryLabel)).findAny()
        .orElse(null);
  }

  public CategorySpreadsheetConfiguration getCategorySpreadsheetConfiguration(Parameter category) {
    if (getSpreadsheetConfiguration() == null) {
      this.setSpreadsheetConfiguration(new SpreadsheetConfiguration());
    }
    return this.getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList().stream()
        .filter(categorySpreadsheetConfiguration -> {
          if (categorySpreadsheetConfiguration.getTemplateCategory() != null) {
            return category.getValue()
                .equals(categorySpreadsheetConfiguration.getTemplateCategory().getValue());
          }
          return false;
        }).findFirst().orElse(null);
  }

  public Set<String> getHiddenIdentifiersByCategory(Parameter category, QuestAppTypeEnum modeType) {
    CategorySpreadsheetConfiguration configuration = getCategorySpreadsheetConfiguration(category);
    if (modeType.equals(QuestAppTypeEnum.COMPANY)) {
      return configuration.getHiddenIdentifiersForCompanyPortal();
    }
    if (modeType.equals(QuestAppTypeEnum.INVESTOR)) {
      return configuration.getHiddenIdentifiersForInvestorPortal();
    }
    return configuration.getHiddenIdentifiers();
  }

  public List<Period> getFromSpreadsheetConfiguration(Parameter category,
      QuestAppTypeEnum modeType) {
    List<Period> result = new ArrayList<>();
    getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList().stream().filter(
        categorySpreadsheetConfiguration -> category
            == categorySpreadsheetConfiguration.getTemplateCategory()).findFirst().ifPresent(
        configuration -> result.addAll(configuration.getIdentifiers().stream().filter(
                period -> {
                  if (modeType.equals(QuestAppTypeEnum.COMPANY)) {
                    return !configuration.getHiddenIdentifiersForCompanyPortal()
                        .contains(period.getIdentifier());
                  }
                  if (modeType.equals(QuestAppTypeEnum.INVESTOR)) {
                    return !configuration.getHiddenIdentifiersForInvestorPortal()
                        .contains(period.getIdentifier());
                  }
                  return !configuration.getHiddenIdentifiers().contains(period.getIdentifier());
                })
            .toList()));
    return result;
  }

  public List<Period> getAllFromSpreadsheetConfiguration(Parameter category) {
    List<Period> result = new ArrayList<>();
    getSpreadsheetConfiguration().getCategorySpreadsheetConfigurationList().stream().filter(
        categorySpreadsheetConfiguration -> category
            == categorySpreadsheetConfiguration.getTemplateCategory()).findFirst().ifPresent(
        configuration -> result.addAll(configuration.getIdentifiers().stream().toList()));
    return result;
  }

  @Override
  public List<Shareholder> getShareholders(String name) {
    CapTable capTable = null;
    if (this.getCapitalization() != null) {
      capTable = this.getCapitalization().getCapTables().stream()
          .filter(ci -> name == null || name.equals(ci.getName()))
          .findAny()
          .orElse(null);
    }
    if (capTable != null) {
      return capTable.getShareholders();
    } else {
      if (this.getCapitalization() != null && !this.getCapitalization().getCapTables().isEmpty()) {
        return this.getCapitalization().getCapTables().get(0).getShareholders();
      } else {
        return new ArrayList<>();
      }
    }
  }

  @Override
  public void setShareholders(List<Shareholder> shareholders, String name) {
    CapTable capTable = this.getCapitalization().getCapTables().stream()
        .filter(ci -> name.equals(ci.getName())).findAny().orElse(null);
    if (capTable != null) {
      capTable.setShareholders(shareholders);
    }

  }

  @Override
  public List<ShareholdingEvent> getShareholdingEvents(String name) {
    CapTable capTable = this.getCapitalization().getCapTables().stream()
        .filter(ci -> name.equals(ci.getName())).findAny().orElse(null);
    if (capTable != null) {
      return capTable.getShareholdingEvents();
    } else {
      return new ArrayList<>();
    }
  }

  @Override
  public void setShareholdingEvents(List<ShareholdingEvent> shareholdingEvents, String name) {
    CapTable capTable = this.getCapitalization().getCapTables().stream()
        .filter(ci -> name.equals(ci.getName())).findAny().orElse(null);
    if (capTable != null) {
      capTable.setShareholdingEvents(shareholdingEvents);
    }
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (companyOwners != null) {
      owners.addAll(companyOwners);
    }
    return owners;
  }
}
