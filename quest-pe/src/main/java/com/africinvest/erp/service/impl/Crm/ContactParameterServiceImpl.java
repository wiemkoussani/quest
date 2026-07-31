package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;

import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactParameterServiceImpl implements IContactParameterService {

  public static final long IDENTIFIED_PARAM_ID = -2;
  public static final long PIPELINE_PARAM_ID = -3;
  public static final long IN_PORTFOLIO_PARAM_ID = -4;
  public static final long EXIT_PARAM_ID = -5;

  private final IParameterService paramService;

  private final IParameterTypesService parameterTypesService;

  private final AfricinvestEntityRepository africinvestEntityRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final IOfficeService officeService;
  private final ParameterMapper parameterMapper;

  @Override
  public ContactFilterParametersDto getcontactFilterParameters() {
    ContactFilterParametersDto contactAdvancedSearchParametersDto = new ContactFilterParametersDto();
    ParameterDto identifiedParam = new ParameterDto(CompanyStatusEnum.IDENTIFIED.toString());
    identifiedParam.setId(IDENTIFIED_PARAM_ID);
    contactAdvancedSearchParametersDto.getTypes().add(identifiedParam);
    ParameterDto pipelineParam = new ParameterDto(CompanyStatusEnum.PIPELINE.toString());
    pipelineParam.setId(PIPELINE_PARAM_ID);
    contactAdvancedSearchParametersDto.getTypes().add(pipelineParam);
    ParameterDto inPortfolioParam = new ParameterDto(CompanyStatusEnum.IN_PORTFOLIO.toString());
    inPortfolioParam.setId(IN_PORTFOLIO_PARAM_ID);
    contactAdvancedSearchParametersDto.getTypes().add(inPortfolioParam);
    ParameterDto exitedParam = new ParameterDto(CompanyStatusEnum.EXITED.toString());
    exitedParam.setId(EXIT_PARAM_ID);
    contactAdvancedSearchParametersDto.getTypes().add(exitedParam);
    contactAdvancedSearchParametersDto.getTypes()
        .addAll(parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE));
    contactAdvancedSearchParametersDto.getTypes()
        .addAll(parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    contactAdvancedSearchParametersDto.setRegions(paramService.getRegions());
    return contactAdvancedSearchParametersDto;
  }

  public List<AfricinvestEntityDto> getCompanyiesAndInvestorsAndOtherCompanies() {
    List<AfricinvestEntityDto> employedByList = new ArrayList<>();
    List<AfricinvestEntity> africinvestEntity = africinvestEntityRepository.findAll();
    for (AfricinvestEntity entity : africinvestEntity) {
      if (entity instanceof Company || entity instanceof Investor
          || entity instanceof OtherCompany) {
        employedByList.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(entity));
      }
    }
    return employedByList;
  }

  @Override
  @Transactional
  public RelationParametersDto getRelationParameter() {
    RelationParametersDto relationParametersDto = new RelationParametersDto();
    relationParametersDto.setRelationTypesList(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.RELATION_TYPE));
    return relationParametersDto;
  }

  @Override
  @Transactional
  public ContactParametersDto getContactParameter() {
    ContactParametersDto contactParametersDto = new ContactParametersDto();
    contactParametersDto.setTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_TYPE));
    contactParametersDto.setStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_STATUS));
    contactParametersDto.setRegions(paramService.getRegions());
    contactParametersDto.setImportances(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_IMPORTANCE));
    contactParametersDto.setLinkedTo(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_LINKEDTO));
    contactParametersDto.setEmailTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.EMAIL_TYPE));
    contactParametersDto.setPhoneTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.PHONE_NUMBER_TYPE));
    contactParametersDto.setAddressTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ADDRESS_TYPE));
    contactParametersDto.setJobTitles(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_JOB));
    contactParametersDto.setNationalities(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_NATIONALITY));
    contactParametersDto.setOffices(officeService.getOffices());
    return contactParametersDto;
  }

  @Override
  public List<ParameterModelDTO> getContactJobTitlesForModel() {
    return parameterTypesService.getParameterByType(ParameterTypeEnum.CONTACT_JOB).stream()
            .map(parameterMapper::parameterToParameterModelDTO)
            .collect(Collectors.toList());
  }

  @Override
  public List<ParameterNameValueModelDTO> getContactTypesForModel() {
    List<ParameterNameValueModelDTO> result = new ArrayList<>();

    // Hard-coded enums
    result.add(new ParameterNameValueModelDTO("DEAL", CompanyStatusEnum.IDENTIFIED.toString()));
    result.add(new ParameterNameValueModelDTO("DEAL", CompanyStatusEnum.PIPELINE.toString()));
    result.add(new ParameterNameValueModelDTO("DEAL", CompanyStatusEnum.IN_PORTFOLIO.toString()));
    result.add(new ParameterNameValueModelDTO("DEAL", CompanyStatusEnum.EXITED.toString()));

    // Dynamic OTHER_COMPANY_TYPE
    parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE)
            .forEach(p -> result.add(new ParameterNameValueModelDTO("OTHER", p.getValue())));
    // Dynamic INVESTOR_CATEGORY
    parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY)
            .forEach(p -> result.add(new ParameterNameValueModelDTO("INVESTOR", p.getValue())));

    return result;
  }
}

