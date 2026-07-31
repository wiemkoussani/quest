package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Entity
@Setter
@Getter
@Audited
public class TaskFormCompanyFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;//

  @OneToOne(cascade = {CascadeType.ALL})
  private Address fullAddress;
  @Column
  private Long companyId;


  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter africinvestSector;//

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency financialsCurrency; //

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency; //

  @Column
  private Integer asOfYear; //

  @ManyToMany(fetch = FetchType.LAZY)
  private Set<AfricinvestEntity> contacts;  //

  @Column(columnDefinition = "TEXT")
  private String businessDescription; //

  @Column(columnDefinition = "TEXT")
  private String description; //

  @Column
  private Boolean femaleLed; //


  @Column
  private Boolean youthLed; //

  @Column
  private Date incorporationDate;
  @Column(columnDefinition = "TEXT")
  private String keyStakeholders;  //

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter businessModelType;  //

  @OneToOne(fetch = FetchType.LAZY)
  private Document logo; //

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Location country; //

  @ManyToMany(fetch = FetchType.LAZY, targetEntity = LocationParticipation.class)
  @JoinTable(name = "COMPANIES_OPERATION_COUNTRIES_PARTICIPATION_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<LocationParticipation> countriesParticipationOfOperations; //


  @Column
  private Date dateOfStartOfActivity;  //

  @Column
  private Double ebitda;  //

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter eAndgCategory; //
  @Column
  private Double equity;  //

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter financialESGSector; //

  @Column
  private Integer identificationYear;//

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter legalForm;  //

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter monitoringCategory;//


  @Column
  private String name; //


  @Column
  private Double netIncome; //

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Office office; //


  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity parentGroup;//


  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity auditors; //


  @Column
  private String shortName;//

  @Column
  private String dropboxLink;
  @Column
  private String alias; //

  @ManyToMany(fetch = FetchType.LAZY, targetEntity = GICSParticipation.class)
  @JoinTable(name = "COMPANIES_SECTORS_PARTICIPATION_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_PARTICIPATION_ID", referencedColumnName = "id"))
  private List<GICSParticipation> sectorsParticipation; //

  @Column
  private CompanyDynamicStatusEnum status; //


  @Column
  private Double netEquity; //
  @Column
  private Double turnover; //
  @Column
  private Double totalAssets; //

  @Column
  private String website;//


  @Column(columnDefinition = "TEXT")
  private String shareholdingText; //

  @Column
  private Long numberOfEmployees;  //

  @Column
  private Double netDebt; //

  @Column
  private String anticipatedOwnership;


  @OneToMany
  private List<Document> legalFiles;//

//


  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "TASK_COMPANY_TAGS", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> tags;  //


  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANIES_SECTORS_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_ID", referencedColumnName = "id"))
  private List<GICS> sectors; //


  @Deprecated
  @ManyToOne
  private AIUser companyOwner;//


  @ManyToMany
  private Set<AIUser> companyOwners;//


  @Column
  private String phone;

  @Column
  private String uniqueIdentifier;

  @Column
  private String rib;

  @Column
  private Double revenue; //
  @Column
  private Double salaries; //

  @ManyToMany(targetEntity = CompanyKeyDate.class)
  @JoinTable(name = "COMPANIES_KEYS_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "KEY_ID", referencedColumnName = "id"))
  private List<CompanyKeyDate> companyKeys;

  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANY_SECTORS_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_ID", referencedColumnName = "id"))
  private List<GICS> companySector;

  @ManyToMany(targetEntity = GICS.class)
  @JoinTable(name = "COMPANY_GROUP_INDUSTRY_TASK", joinColumns = @JoinColumn(name = "COMPANY_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SECTOR_ID", referencedColumnName = "id"))
  private List<GICS> companyGroupIndustry;


  public TaskFormCompanyFields() {

    countriesParticipationOfOperations = new ArrayList<>();
    sectorsParticipation = new ArrayList<>();
    tags = new HashSet<>();
    contacts = new HashSet<>();
    companyKeys = new ArrayList<>();
  }

}
