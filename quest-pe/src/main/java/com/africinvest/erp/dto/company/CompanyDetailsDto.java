package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealGridDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyDetailsDto {

  private String address;

  private AddressDto fullAddress;

  private String phone;

  private String anticipatedOwnership;

  private CurrencyDto financialsCurrency;

  private CurrencyDto currency;

  private AfricinvestEntityCategoryEnum category;

  private ParameterDto africinvestSector;

  private Integer asOfYear;

  private Set<AfricinvestEntityDto> contacts;

  private String businessDescription;

  private String companyDescription;

  private Boolean femaleLed;

  private Boolean youthLed;

  private String keyStakeholders;

  private ParameterDto businessModelType;

  private DocumentDto companyLogo;

  private LocationDto country;

  // private List<LocationDto> countriesOfOperations;
  private List<LocationParticipationDto> countriesOfOperations;

  private Long dateOfStartOfActivity;

  private List<DealGridDto> deals;

  private Double ebitda;

  private ParameterDto eAndgCategory;

  private Double equity;
  private Double netEquity;

  private ParameterDto financialESGSector;

  private Long id;

  private Integer identificationYear;

  private Long incorporationDate;

  private ParameterDto legalForm;

  private String otherLegalForm;

  private ParameterDto monitoringCategory;

  private String name;

  private Double netIncome;

  private OfficeDto office;

  private AfricinvestEntityDto parentGroup;

  private AfricinvestEntityDto auditors;

  private String shortName;

  private String alias;

  // private List<GICSDto> sectors;

  private List<GICSParticipationDto> sectors;

  private List<GICSDto> companySector;

  private List<GICSDto> groupIndustry;

  private CompanyDynamicStatusEnum status;

  private Double turnover;

  private Double totalAssets;

  private String website;

  private String shareholdingText;

  private Long numberOfEmployees;

  private Double netDebt;

  private List<DocumentDto> legalFiles;

  private List<ContactInfoDto> telephones = new ArrayList<ContactInfoDto>();

  private List<Long> deletedInfos = new ArrayList<Long>();

  private ArrayList<CompanyKeyDateDto> companyKeys;

  private Set<AIUserDto> companyOwners;

  private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();

  private ParameterDto companyType;

  private SubmittedFormDto submittedForm;

  private String dropboxLink;

  private Double revenue;

  private Double salaries;

  private Long asOfDate;

  private Date closingDate;

  private Boolean closingDateDisabled;

  private String rib;

  private String uniqueIdentifier;

  private Date issuanceDate;

  private Long predominantPrimarySectorId;

  private Long predominantSecondarySectorId;

  private String statusOpportunity;

  private String type;

  private boolean hasGrant;

  public CompanyDetailsDto() {
    this.countriesOfOperations = new ArrayList<LocationParticipationDto>();
    this.deals = new ArrayList<DealGridDto>();
    this.sectors = new ArrayList<GICSParticipationDto>();
    this.companySector = new ArrayList<>();
    this.groupIndustry = new ArrayList<>();
    this.legalFiles = new ArrayList<DocumentDto>();
    this.telephones = new ArrayList<>();
    this.deletedInfos = new ArrayList<>();
    this.companyKeys = new ArrayList<CompanyKeyDateDto>();
  }
}
