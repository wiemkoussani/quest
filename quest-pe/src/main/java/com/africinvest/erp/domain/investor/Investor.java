package com.africinvest.erp.domain.investor;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.service.chat.IMember;
import com.africinvest.utils.annotations.*;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@RuleEntity(converter = @EntityConverter(converterClass = InvestorMapper.class, converterFunctionName = "investorToInvestorGridDto"),
    customFieldScopes = {SubModuleScopeEnum.INVESTOR_PROFILE})
@Getter
@Setter
public class Investor extends AfricinvestEntity implements IMember, OwnedEntity {

  @OneToOne(fetch = FetchType.LAZY)
  private AfricinvestEntitySummary investorEntity;

  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityEnumType investorEntityType;

  @Column(columnDefinition = "TEXT")
  private String adress;

  @FollowsRule
  @RuleField(entityName = "address")
  @OneToMany(mappedBy = "investor")
  private List<Address> addresses = new ArrayList<>();

  @Column(columnDefinition = "TEXT")
  private String about;

  @ManyToMany(targetEntity = Activity.class)
  @JoinTable(name = "INVESTOR_ACTIVITIES", joinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ACTIVITY_ID", referencedColumnName = "id"))
  private List<Activity> activities;

  @OneToMany(targetEntity = BankAccount.class, mappedBy = "investor")
  private List<BankAccount> bankAccounts;

  @Deprecated
  @OneToOne
  private Company company;

  @RuleField(entityTypes = Country.class, isInherited = false)
  @ManyToMany(targetEntity = Country.class)
  @JoinTable(name = "INVESTOR_COUNTRIES", joinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<Location> countries;


  @RuleField(entityTypes = {Contact.class, Company.class},
      filter = {@Filter(field = "category", values = {"OTHER", "null"})},
      isInherited = false)
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "INVESTOR_PLACEMENTAGENT", joinColumns = @JoinColumn(name = "INVESTOR_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PLACEMENTAGENT_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> placementAgent;

  @RuleField(parameterTypes = {ParameterTypeEnum.INVESTOR_CATEGORY}, isInherited = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investorCategory;

  @Column
  private Date creationDate;


  @Column(columnDefinition = "boolean default false")
  private boolean disabled;

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents;


  @OneToMany(targetEntity = FundRaising.class, mappedBy = "investor")
  private List<FundRaising> fundRaising;


  @OneToMany(targetEntity = FundContacts.class, mappedBy = "investor")
  private List<FundContacts> fundContacts;

  @Deprecated
  @Column
  private String institutionName;


  @OneToOne(mappedBy = "investor")
  private KYCInvestor kycInvestor;


  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<Relation> relations;

  @Deprecated
  @Column
  private String shortName;

  @Column
  private String sourcedBy;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private InvestorStatusEnum status;

  @OneToMany(targetEntity = Vehicle.class, mappedBy = "investor")
  private List<Vehicle> vehicles;


  @Column
  private String website;

  @RuleField(isInherited = false)
  @Column
  private Long aum;

  @Column
  private String otherFundExposure;

  @RuleField(isInherited = false)
  @Column
  private Date establishmentDate;

  @Column
  private Boolean africaInvestor;

  @Column
  private Boolean activePeInvestor;

  @Column
  private Boolean activeVcInvestor;

  @Column
  private Boolean activeDebtInvestorProvider;

  @Column
  private Boolean impactInvestor;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private InvestorTypeEnum investorType;

  @Deprecated
  @ManyToOne
  private AIUser investorOwner;


  @RuleField(alertRoleField = true, isInherited = false)
  @FollowsRule
  @ManyToMany
  private Set<AIUser> investorOwners;


  @Deprecated
  @Column(columnDefinition = "boolean default false")
  private boolean confidential;

  @OneToOne(cascade = CascadeType.PERSIST)
  private Address fullAddress;

  @OneToOne
  private SubmittedForm submittedForm;

  @Column
  private Boolean auditField = false;

  public Investor() {
    this.activities = new ArrayList<>();
    this.bankAccounts = new ArrayList<>();
    this.countries = new ArrayList<>();
    this.documents = new ArrayList<>();
    this.fundRaising = new ArrayList<>();
    this.fundContacts = new ArrayList<>();
    this.relations = new HashSet<>();
    this.placementAgent = new ArrayList<>();
    this.investorOwners = new HashSet<>();
  }

  public Investor(AfricinvestEntitySummary investorEntity, Parameter investorCategory, Date creationDate,
      InvestorStatusEnum status, String website,
      AIUser investorOwner, boolean confidential, Address fullAddress) {
    this.investorEntity = investorEntity;
    this.investorCategory = investorCategory;
    this.creationDate = creationDate;
    this.status = status;
    this.website = website;
    this.investorOwner = investorOwner;
    this.confidential = false;
    this.fullAddress = fullAddress;
  }

  public Investor(AfricinvestEntitySummary investorEntity, Parameter investorCategory, Date creationDate,
      InvestorStatusEnum status, String website,
      AIUser investorOwner, boolean confidential, Address fullAddress,
      AfricinvestEntityEnumType investorEntityType) {
    this.investorEntity = investorEntity;
    this.investorEntityType = investorEntityType;
    this.investorCategory = investorCategory;
    this.creationDate = creationDate;
    this.status = status;
    this.website = website;
    this.investorOwner = investorOwner;
    this.confidential = false;
    this.fullAddress = fullAddress;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Investor investor) {
      if (Objects.equals(super.getId(), investor.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (investorOwners != null) {
      owners.addAll(investorOwners);
    }
    return owners;
  }
}
