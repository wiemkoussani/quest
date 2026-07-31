package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookCompanySummaryParametersDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.outlook.IOutlookCompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutlookCompanyServiceImpl implements IOutlookCompanyService {

  final CompanyRepository companyRepository;
  final MeetingRepository meetingRepository;
  private final IParameterService paramService;
  private final ICompanySummaryService companySummaryService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final CompanyMapper companyMapper;
  private final IOfficeService officeService;
  private final AIUserMapper aiUserMapper;
  private final AIUserRepository aiUserRepository;
  private final IParameterTypesService parameterTypesService;


  @Override
  @Transactional
  public OutlookCompanySummaryParametersDto getCompanyParameters() {
    OutlookCompanySummaryParametersDto companyParameters = new OutlookCompanySummaryParametersDto();
    companyParameters.setCountries(paramService.getRegions());
    companyParameters.setOtherTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE));
    companyParameters.setInvestorTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    companyParameters.setContacts(
        africinvestEntitySummaryRepository.findByType(AfricinvestEntityEnumType.CONTACT).stream()
            .map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto).toList());
    companyParameters.setCompanyOwners(
        aiUserRepository.findAll().stream().map(aiUserMapper::aiUsertoAIUserDto)
            .toList());
    companyParameters.setTags(
        africinvestEntityMapper.africinvestEntitySummaryListToOutlookTagsDtoList(africinvestEntitySummaryRepository.findByType(AfricinvestEntityEnumType.TAG)));
    companyParameters.setOffices(officeService.getOffices());
    return companyParameters;
  }

  @Override
  @Transactional
  public CompanySummaryDto saveCompany(CompanySummaryDto company)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException {
    if (company.getId() == 0) {
      company.setId(null);
    }
    if (company.getFullAddress() != null) {
      if (company.getFullAddress().getId() == 0) {
        company.getFullAddress().setId(null);
      }
    }
    return companySummaryService.saveCompanySummary(company);

  }

  @Override
  public List<CompanyShortNameDto> getCompaniesInPortfolio() {
    List<CompanyShortNameDto> companies = new ArrayList<>();
    for (Company company : companyRepository.findActiveCompanies()) {
      companies.add(companyMapper.companyToCompanyShortNameDto(company));
    }
    return companies;

  }

  @Override
  public List<MeetingDto> findMeetingsCompanies() {
    List<Meeting> companiesMeetings = new ArrayList<>();
    List<Meeting> meetings;
    List<Company> companies = companyRepository.findAll();
    for (Company company : companies) {
      meetings = meetingRepository.findMeetingsByCompany(company);
      companiesMeetings.addAll(meetings);
    }
    List<MeetingDto> meetingsDto = new ArrayList<>();
    for (Meeting meeting : companiesMeetings) {
      meetingsDto.add(companyMapper.meetingToMeetingDto(meeting));
    }
    return meetingsDto;
  }

}
