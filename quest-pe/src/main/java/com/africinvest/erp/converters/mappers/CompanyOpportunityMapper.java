package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.CompanyOpportunityDto;
import com.africinvest.erp.enumerations.CompanyOpportunityStatusEnum;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.views.CompanyOpportunityView;
import com.africinvest.erp.views.GICSView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.beans.factory.annotation.Autowired;


@Mapper(config = GlobalMapperConfig.class, uses = {
    AddressMapper.class,
    AfricinvestEntityMapper.class,
    DealCompanyParametersMapper.class,
    GICSMapper.class,
    ParameterMapper.class,
    CommonMapperService.class,
    CompanyMapper.class,
    CurrencyMapper.class,
    LocationMapper.class,
    DocumentMapper.class,
    SubmittedFormMapper.class,

})
public abstract class CompanyOpportunityMapper {

  @Autowired
  CompanyOpportunityRepository companyOpportunityRepository;

  public CompanyOpportunity companyOpportunityDtoToCompanyOpportunity(CompanyDetailsDto dto) {
    CompanyOpportunity company =
        dto.getId() != null ? companyOpportunityRepository.findById(dto.getId()).orElse(null) : new CompanyOpportunity();

    if (company != null && company.getStatus() != null && company.getStatus().equals(CompanyOpportunityStatusEnum.VALIDATED)) {
      return company;
    }
    return companyOpportunityDtoToCompanyOpportunityLocal(company, dto);
  }

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "type", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "countriesParticipationOfOperations", ignore = true)
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "companyKeyDates", source = "companyKeys")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "businessDescription", source = "businessDescription", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "countriesOfOperations", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  protected abstract CompanyOpportunity companyOpportunityDtoToCompanyOpportunityLocal(@MappingTarget CompanyOpportunity company,
      CompanyDetailsDto dto);


  @Mapping(target = "status", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "office", ignore = true)
  @Mapping(target = "country", source = "fullAddress.country")
  public abstract void companyToCompanyOpportunity(@MappingTarget CompanyOpportunity companyOpportunity, Company company);

  @Mapping(target = "type", constant = "COMPANY")
  @Mapping(target = "status", source = "statusOpportunity")
  public abstract CompanyOpportunityDto companyOpportunityToCompanyOpportunityDto(CompanyOpportunity companyOpportunity);

  @Mapping(target = "countriesOfOperations", source = "countriesParticipationOfOperations")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "telephones", source = "info", qualifiedByName = "getCompanyInfo")
  @Mapping(target = "companyType", source = "type")
  @Mapping(target = "companyKeys", source = "companyKeyDates")
  @Mapping(target = "companyDescription", source = "description")
  @Mapping(target = "groupIndustry", source = "companyGroupIndustry")
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "type", constant = "COMPANY")
  @Mapping(target = "companyLogo", ignore = true)
  public abstract CompanyDetailsDto companyOpportunityToCompanyDetailsDto(CompanyOpportunity companyOpportunity);


  @Mapping(target = "countriesParticipationOfOperations", source = "countriesOfOperations")
  @Mapping(target = "incorporationDate", source = "incorporationDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "dateOfStartOfActivity", source = "dateOfStartOfActivity", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "description", source = "companyDescription")
  @Mapping(target = "companyKeyDates", source = "companyKeys")
  @Mapping(target = "companyGroupIndustry", source = "groupIndustry")
  @Mapping(target = "type", source = "companyType")
  @Mapping(target = "businessDescription", source = "businessDescription", qualifiedByName = "transformTextEditorString")
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "countriesOfOperations", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  public abstract CompanyOpportunity companyDetailsDtoToCompanyOpportunity(CompanyDetailsDto dto);

  public abstract CompanyOpportunity CompanyOpportunityViewToCompanyOpportunity(CompanyOpportunityView companyOpportunity);
}
