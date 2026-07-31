package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.*;

import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyDto implements MergeMailingTagReplacement {

  private ParameterDto africinvestSector;

  private String businessDescription;

  private Set<AfricinvestEntityDto> contacts;

  private CompanyDynamicStatusEnum companyStatus;

  private LocationDto country;

  private ParameterDto financialESGSector;

  private Long id;

  private Long identificationDate;

  private Integer identificationYear;

  private String name;

  private OfficeDto office;

  private AfricinvestEntityDto parentGroup;

  @Deprecated
  private AfricinvestEntityDto auditors;

  private List<AfricinvestEntityDto> auditorsList;

  private ParameterDto statusCompany;

  private String shortName;

  private String alias;

  private String keyStakeholders;

  private CompanyStatusConfigDto status;

  private Double shareholdingPercentage;

  private List<GICSParticipationDto> sectors;

  private List<GICSDto> sectorList;

  private String description;

  private List<ContactInfoDto> telephones = new ArrayList<ContactInfoDto>();

  private List<Long> deletedInfos = new ArrayList<Long>();


  private Set<AIUserDto> companyOwners = new HashSet<>();


  private List<GICSDto> companyIndustries;

  private LocationDto governorate;

  private LocationDto delegation;

  private ParameterDto legalForm;
  private boolean confidential;

  private SubmittedFormDto submittedForm;

  private Date closingDate;

  private Boolean closingDateDisabled;

  private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();

  private String rib;

  private String uniqueIdentifier;

  private Date issuanceDate;

  private String address;

  private AfricinvestEntityCategoryEnum category;

  private ParameterDto type;

  private boolean hasGrant;




    public CompanyDto() {
    this.sectors = new ArrayList<GICSParticipationDto>();
    this.sectorList = new ArrayList<GICSDto>();
    this.telephones = new ArrayList<>();
    this.deletedInfos = new ArrayList<>();
    this.tags = new ArrayList<>();
    this.auditorsList = new ArrayList<>();
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if(mergeTag.getTagName().equals("companyName")){
      return shortName;
    }
    if(mergeTag.getTagName().equals("sector")){
      return africinvestSector != null ? africinvestSector.getValue() : "-";
    }
    if(mergeTag.getTagName().equals("country")){
      return country != null ? country.getName() : "-";
    }
    return "";
  }
}
