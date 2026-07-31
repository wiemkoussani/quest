package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OtherAeParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class OverviewCompanyProfileDto {

  private CompanyNameDto company;

  private DocumentDto companyLogo;

  private String name;

  private String shortName;

  private String alias;

  private ParameterDto financialESGSector;

  private List<GICSParticipationDto> sectors = new ArrayList<>();

  private AfricinvestEntityDto parentGroup;

  private String address;

  private AddressDto fullAddress = new AddressDto();

  private String phone;

  private List<LocationParticipationDto> countriesOfOperations = new ArrayList<>();

  private String companyDescription;

  private Boolean femaleLed;

  private Boolean youthLed;

  private ParameterDto businessModelType;

  private String website;

  private String dropboxLink;

  private ParameterDto monitoringCategory;

  private List<GICSDto> sector;

  private List<GICSDto> groupIndustry;

  private List<GICSDto> industry;

  private List<GICSDto> subIndustry;

  private String smeMfi;

  private LocationDto delegation;

  private ArrayList<OtherAeParameterDto> companyProfileparams = new ArrayList<>();

  private Set<AfricinvestEntityDto> contacts;

  private List<CompanyKeyDateDto> companyKeys = new ArrayList<>();

  private ParameterDto legalForm;

  private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();

  private Date closingDate;

  private Boolean closingDateDisabled;

  private Long predominantPrimarySectorId;

  private Long predominantSecondarySectorId;

  private String uniqueIdentifier;

  private String rib;

  private Boolean hasGrant;
}
