package com.africinvest.erp.domain.dealAndCompanyOpportunity;

import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyOpportunityStatusEnum;
import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Entity
@Getter
@Setter
public class CompanyOpportunity {

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter africinvestSector;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityCategoryEnum category = AfricinvestEntityCategoryEnum.DEAL;
  @Column
  private String name;
  @Column
  private String shortName;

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

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter type;

  @ManyToMany(targetEntity = Location.class)
  @JoinTable(name = "COMPANY_OPPORTUNITY_OPERATION_COUNTRIES", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<Location> countriesOfOperations = new ArrayList<>();

  @ManyToMany(fetch = FetchType.LAZY, targetEntity = LocationParticipation.class)
  @JoinTable(name = "COMPANY_OPPORTUNITY_OPERATION_COUNTRIES_PARTICIPATION", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<LocationParticipation> countriesParticipationOfOperations;

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency financialsCurrency;

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Location country;

  @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Document companyLogo;

  @Column
  private Date dateOfStartOfActivity;

  @Column
  private Double ebitda;

  @Column
  private Double equity;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter eAndgCategory;

  @Column
  private Boolean femaleLed;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter financialESGSector;

  @Column
  private Integer identificationYear;

  @Column
  private Date incorporationDate;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter legalForm;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter monitoringCategory;

  @Column
  private Double netIncome;

  @Column
  private Double netEquity;

  @Column
  private String dropboxLink;

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity parentGroup;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter status;


  @Column
  private Double turnover;

  @Column
  private Double totalAssets;

  @Column(columnDefinition = "TEXT")
  private String shareholdingText;

  @Column
  private Long numberOfEmployees;

  @Column
  private Double netDebt;

  @Column(columnDefinition = "TEXT")
  private String keyStakeholders;

  @Column(columnDefinition = "TEXT")
  private String description;


  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANY_OPPORTUNITY_SECTORS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
  private List<GICS> companySector;

  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANY_OPPORTUNITY_INDUSTRY", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDUSTRY_ID", referencedColumnName = "id"))
  private List<GICS> companyGroupIndustry;

  @OneToMany(targetEntity = CompanyKeyDate.class, mappedBy = "companyOpportunity")
  private List<CompanyKeyDate> companyKeyDates = new ArrayList<>();

  @OneToMany(targetEntity = ContactInfo.class)
  private List<ContactInfo> info;

  @Column
  private String address;
  @OneToOne(cascade = CascadeType.MERGE)
  private Address fullAddress;
  @Column
  private String website;
  private String phone;
  @ManyToMany
  private Set<AfricinvestEntity> contacts;
  @OneToOne(cascade = CascadeType.ALL)
  private SubmittedForm submittedForm;

  @Column
  private Double revenue;
  @Column
  private Date closingDate;

  @Column
  private Boolean closingDateDisabled;

  @Column
  private Double salaries;

  @Column
  private String rib;

  @Column
  private String uniqueIdentifier;
  @Column
  private Date issuanceDate;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "CompanyOpportunity_Tags", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> tags;
  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Office office;
  @Column
  @Enumerated(EnumType.STRING)
  private CompanyOpportunityStatusEnum statusOpportunity;
  @ManyToOne(fetch = FetchType.LAZY)
  private Company sicarCompany;
  @ManyToOne(fetch = FetchType.LAZY)
  private Company validateCompany;
  @OneToMany(mappedBy = "companyOpportunity")
  private List<DealOpportunity> dealOpportunities;


  public CompanyOpportunity() {
    this.countriesParticipationOfOperations = new ArrayList<>();
    this.contacts = new HashSet<>();
    this.dealOpportunities = new ArrayList<>();
    this.companySector = new ArrayList<>();
    this.companyGroupIndustry = new ArrayList<>();
    this.info = new ArrayList<>();
    this.tags = new HashSet<>();

  }
}

