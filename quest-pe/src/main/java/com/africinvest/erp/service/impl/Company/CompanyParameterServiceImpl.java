package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.OtherGovernorateMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.domain.parameter.OtherParameter;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.company.CompanyParameters;
import com.africinvest.erp.dto.company.CompanySummaryParametersDto;
import com.africinvest.erp.dto.company.MeetingParametersDto;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import com.africinvest.erp.dto.parameter.OtherParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyParameterServiceImpl implements ICompanyParameterService {

  private final IParameterService parameterService;

  private final IParameterTypesService parameterTypesService;

  private final AIUserRepository userRepository;

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository;

  private final EnvironmentFieldsRepository environmentFieldsRepository;

  private final StatusRepository statusRepository;

  private final IOfficeService officeService;

  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  private final OtherParameterRepository otherParameterRepository;

  private final ParameterMapper parameterMapper;

  private final DealRepository dealRepository;

  private final OtherGovernorateRepository otherGovernorateRepository;

  private final OtherGovernorateMapper otherGovernorateMapper;


  @Override
  @Transactional
  public CompanyParameters getCompanyParameters() {
    CompanyParameters companyParameters = new CompanyParameters();
    companyParameters.setAfricinvestSectors(parameterTypesService.getCollectionByType(ParameterTypeEnum.AFRICINVEST_SECTOR));
    companyParameters.setCompanyStatus(parameterTypesService.getCollectionByType(ParameterTypeEnum.COMPANY_STATUS));
    companyParameters.setCountries(parameterService.getRegions());
    companyParameters.setSectors(parameterService.getSectors());
    companyParameters.setOffices(officeService.getOffices());
    companyParameters.setLegalForms(parameterTypesService.getCollectionByType(ParameterTypeEnum.COMPANY_LEGAL_FORM));
    companyParameters.setEAndsCategories(parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_CATEGORY));
    companyParameters.setCurrencies(parameterService.getCurrencies());
    companyParameters.setMonitoringCategories(parameterTypesService.getCollectionByType(ParameterTypeEnum.MONITORING_CATEGORY));
    companyParameters.setFinancialSectors(parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    companyParameters.setScorings(parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_SCORING));
    companyParameters.setGrades(parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_GRADE));
    companyParameters.setBusinessModelType(parameterTypesService.getCollectionByType(ParameterTypeEnum.BUSINESS_MODEL_TYPE));
    companyParameters.setOtherTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE));
    companyParameters.setInvestorTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    companyParameters.setDealTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_COMPANY_TYPE));
    List<OtherGovernorate> otherGovernorateList = otherGovernorateRepository.findAll();
    List<OtherGovernorateDto> convertedOtherGovernorates = otherGovernorateMapper.otherGovernorateListToOtherGovernorateDtoList(
        otherGovernorateList);
    companyParameters.setGovernorates(convertedOtherGovernorates);
    return companyParameters;

  }

  @Override
  @Transactional
  public MeetingParametersDto getMeetingParameters() {
    MeetingParametersDto meetingParametersDto = new MeetingParametersDto();
    meetingParametersDto.setTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.MEETING_TYPE));
    return meetingParametersDto;
  }

  @Override
  @Transactional
  public ActionParametersDto getActionParameters() {
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> usersDto = new ArrayList<>();
    for (AIUser aiUser : allActiveUsers) {
      AIUserDto aiuserDto = new AIUserDto();
      aiuserDto.setId(aiUser.getId());
      aiuserDto.setFirstName(aiUser.getFirstName());
      aiuserDto.setLastName(aiUser.getLastName());
      aiuserDto.setEmail(aiUser.getEmail());
      usersDto.add(aiuserDto);
    }
    ActionParametersDto actionParameters = new ActionParametersDto();
    actionParameters.setOwners(usersDto);
    return actionParameters;
  }


  @Override
  public Map<String, List<FieldConfigurationShortcutDto>> getOverviewFields() {
    Map<String, List<FieldConfigurationShortcutDto>> result = new HashMap<>();

    for (Status status : statusRepository.findAll()) {
      List<FieldConfigurationShortcutDto> overviewFields = new ArrayList<>();
      List<OverviewFieldsStatusConfiguration> configurations = overviewFieldsStatusConfigurationRepository
          .findByStatus(status);
      for (OverviewFieldsStatusConfiguration config : configurations) {
        overviewFields.add(new FieldConfigurationShortcutDto(config.getAssociatedField().getLabel(),
            config.isMandatory(), config.isDisplayed(), config.getAssociatedField().getLabelKey(),
            config.getAssociatedField().getVisibilityKey()));
      }
      result.put(status.getId().toString(), overviewFields);
    }
    return result;
  }

  @Override
  public Map<String, List<FieldConfigurationShortcutDto>> getAboutCompanyFields() {
    Map<String, List<FieldConfigurationShortcutDto>> result = new HashMap<>();
    List<FieldConfigurationShortcutDto> companyOverviewFields = new ArrayList<>();
    List<FieldConfigurationShortcutDto> erpOverviewFields = new ArrayList<>();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configurations =
        environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.findAll();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> companyConfigurations =
        configurations.stream().filter(env -> env.getEnvironmentFields().getEnvironment().equals(QuestAppTypeEnum.COMPANY)).toList();
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> erpConfigurations =
        configurations.stream().filter(env -> env.getEnvironmentFields().getEnvironment().equals(QuestAppTypeEnum.ERP)).toList();

    for (EnvironmentOverviewFieldsConfigurationEnvironmentFields config : companyConfigurations) {
      companyOverviewFields.add(new FieldConfigurationShortcutDto(config.getEnvironmentOverviewFields().getLabel(),
          config.isMandatory(), config.isDisplayed(), null,
          null, config.getEnvironmentOverviewFields().getId(), config.getEnvironmentOverviewFields().getRelatedFieldSetEnum(),
          config.getEnvironmentOverviewFields().getMandatoryFieldsEnum()));
    }
    result.put(QuestAppTypeEnum.COMPANY.toString(), companyOverviewFields);
    for (EnvironmentOverviewFieldsConfigurationEnvironmentFields config : erpConfigurations) {
      erpOverviewFields.add(new FieldConfigurationShortcutDto(config.getEnvironmentOverviewFields().getLabel(),
          config.isMandatory(), config.isDisplayed(), null,
          null, config.getEnvironmentOverviewFields().getId(), config.getEnvironmentOverviewFields().getRelatedFieldSetEnum(),
          config.getEnvironmentOverviewFields().getMandatoryFieldsEnum()));
    }
    result.put(QuestAppTypeEnum.ERP.toString(), erpOverviewFields);
    return result;
  }

  @Override
  public List<FieldConfigurationShortcutDto> getAboutDealCompanyFields(Long companyId) {
    Map<String, FieldConfigurationShortcutDto> map = new HashMap<>();
    List<Deal> relatedDeals = dealRepository.findDealByCompanyId(companyId);
    for (Deal deal : relatedDeals) {
      Long dealStatusId = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getId();

      List<OverviewFieldsStatusConfiguration> configurations = overviewFieldsStatusConfigurationRepository
          .findByStatusId(dealStatusId);
      configurations.forEach(config -> {
        if (map.containsKey(config.getAssociatedField().getLabel())) {
          FieldConfigurationShortcutDto dto = map.get(config.getAssociatedField().getLabel());
          dto.setMandatory(dto.isMandatory() || config.isMandatory());
          dto.setDisplayed(dto.isDisplayed() || config.isDisplayed());
        } else {
          FieldConfigurationShortcutDto dto = new FieldConfigurationShortcutDto(config.getAssociatedField().getLabel(),
              config.isMandatory(), config.isDisplayed(), config.getAssociatedField().getLabelKey(),
              config.getAssociatedField().getVisibilityKey(), config.getAssociatedField().getId());
          map.put(config.getAssociatedField().getLabel(), dto);
        }


      });
    }

    return map.values().stream().toList();
  }

  @Override
  public List<FieldConfigurationShortcutDto> getOverviewFieldsByDealCurrentStatus(Long dealStatusId) {
    List<FieldConfigurationShortcutDto> result = new ArrayList<>();
    List<OverviewFieldsStatusConfiguration> configurations = overviewFieldsStatusConfigurationRepository
        .findByStatusId(dealStatusId);
    configurations.forEach(config -> result.add(new FieldConfigurationShortcutDto(config.getAssociatedField().getLabel(),
        config.isMandatory(), config.isDisplayed(), config.getAssociatedField().getLabelKey(),
        config.getAssociatedField().getVisibilityKey(), config.getAssociatedField().getId())));
    return result;
  }

  @Override
  public CompanySummaryParametersDto getCompanySummaryParameters() {
    CompanySummaryParametersDto companyParams = new CompanySummaryParametersDto();
    companyParams.setCountries(parameterService.getRegions());
    companyParams.setOtherTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE));
    companyParams.setInvestorTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    companyParams.setOffices(officeService.getOffices());
    companyParams.setDealTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_COMPANY_TYPE));
    return companyParams;
  }

  @Override
  public List<CompanyKeyDateParameterDto> getCompanyKeyDate() {
    List<CompanyKeyDateParameterDto> listDto = new ArrayList<>();
    List<CompanyKeyDateParameter> companyKeyDates = companyKeyDateParameterRepository.findByActiveTrueOrderBySortRankAsc();
    for (CompanyKeyDateParameter companyKeyDate : companyKeyDates) {
      listDto.add(dealCompanyParametersMapper.companyKeyDateParameterToCompanyKeyDateParameterDto(
          companyKeyDate));
    }
    return listDto;
  }


  @Override
  public List<OtherParameterDto> getOtherParamBySection(ParameterSectionEnum section) {
    List<OtherParameterDto> listDto = new ArrayList<>();
    List<OtherParameter> otherParameters = otherParameterRepository
        .findByActiveTrueAndSectionOrderBySortRankAsc(section);
    for (OtherParameter param : otherParameters) {
      listDto.add(parameterMapper.otherParameterToOtherParameterDto(param));
    }
    return listDto;
  }
}
