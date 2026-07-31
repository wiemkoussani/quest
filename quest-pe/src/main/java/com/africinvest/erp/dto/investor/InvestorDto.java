package com.africinvest.erp.dto.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.enumerations.InvestorTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorDto {

  private AfricinvestEntityDto investorEntity;

  private AfricinvestEntityEnumType investorEntityType;
  private String name;
  private String adress;

  private List<AddressDto> addresses = new ArrayList<>();

  private String about;

  private Date creationDate;

  private List<LocationDto> countries;

  private ParameterDto investorCategory;

  private List<DocumentDto> documents;

  private List<Long> deletedRelations;

  private Long id;
  @Deprecated
  private String institutionName;

  private List<RelationDto> relations;
  @Deprecated
  private String shortName;

  private String sourcedBy;

  private InvestorStatusEnum status;

  private String website;

  private Long aum;

  private String otherFundExposure;

  private Date establishmentDate;

  private Boolean africaInvestor;

  private Boolean activePeInvestor;

  private Boolean activeVcInvestor;

  private Boolean activeDebtInvestorProvider;

  private Boolean impactInvestor;

  private InvestorTypeEnum investorType;

  private List<AfricinvestEntityDto> placementAgent;

  private Set<AIUserDto> investorOwners;


  private boolean confidential;

  private AddressDto fullAddress;
  private SubmittedFormDto submittedForm;
  private KYCInvestorDto kyc;


  public InvestorDto() {
    this.countries = new ArrayList<>();
    this.documents = new ArrayList<>();
    this.deletedRelations = new ArrayList<>();
    this.relations = new ArrayList<>();
    this.placementAgent = new ArrayList<>();
    this.investorOwners = new HashSet<>();
  }

  public InvestorDto(Long id, AfricinvestEntitySummary investorEntity) {
    this.investorEntity = investorEntity.toAfricinvestEntityDto();
    this.shortName = this.investorEntity.getName();
    this.id = id;
  }
}
