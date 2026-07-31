package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.AffiliateMapper;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ChangingStatusFieldsParameterDto;
import com.africinvest.erp.dto.commons.EnhancementParametersDto;
import com.africinvest.erp.dto.company.AffiliateNameDto;
import com.africinvest.erp.dto.company.AffiliateParametersDto;
import com.africinvest.erp.dto.company.CoInvestorParametersDto;
import com.africinvest.erp.dto.company.CompanyAndDealParameters;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealFilterParametersDto;
import com.africinvest.erp.dto.deal.DealOverviewParametersDto;
import com.africinvest.erp.dto.deal.DealParameters;
import com.africinvest.erp.dto.deal.DealSnapshotFilterParametersDto;
import com.africinvest.erp.dto.deal.DealTeamParametersDto;
import com.africinvest.erp.dto.deal.IncidentParametersDto;
import com.africinvest.erp.dto.deal.SummarizedDealParameters;
import com.africinvest.erp.dto.esg.CertificationParametersDto;
import com.africinvest.erp.dto.esg.RiskRatingParametersDto;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.team.TeamDefinitionDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.ICurrencyService;
import com.africinvest.erp.service.Parameter.IDealParameterService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Workflow.ITransitionWorkflowService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.spv.ISPVService;
import com.africinvest.utils.CollectionUtils;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealParameterServiceImpl implements IDealParameterService {

  private final IParameterService parameterService;
  private final IParameterTypesService parameterTypesService;
  private final IOverviewFieldsParameterService overviewFieldsParameterService;
  private final IFundService fundService;
  private final ICurrencyService currencyService;
  private final ISPVService spvService;
  private final AIUserRepository userRepository;
  private final CompanyRepository companyRepository;
  private final ITransitionWorkflowService transitionWorkflowService;
  private final IWorkflowService workflowService;
  private final FundRepository fundRepository;
  private final FundMapper fundMapper;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final ContactRepository contactRepository;

  private final DealRepository dealRepository;


  private final AffiliateMapper affiliateMapper;

  private final IOfficeService officeService;
  private final AIUserMapper aiUserMapper;
  private final CompanyMapper companyMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ParameterMapper parameterMapper;
  private final ICompanyParameterService companyParameterService;

  @Override
  public CompanyAndDealParameters getCompanyAndDealParameters() {
    CompanyAndDealParameters companyAndDealParameters = new CompanyAndDealParameters();
    companyAndDealParameters.setCountries(parameterService.getRegions());
    companyAndDealParameters.setSectors(parameterService.getSectors());
    companyAndDealParameters.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    List<InvestmentTypeDto> investmentTypeDtos = investmentTypeParameterRepository.findByActiveTrueOrderBySortRankAsc()
        .stream().map(parameterMapper::investmentTypeParameterToInvestmentTypeDto)
        .collect(Collectors.toList());
    companyAndDealParameters.setInvestmentTypes(investmentTypeDtos);
    companyAndDealParameters.setOffices(officeService.getOffices());
    companyAndDealParameters.setFunds(fundService.getFundList(""));
    companyAndDealParameters.setAfricinvestSectors(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.AFRICINVEST_SECTOR));
    companyAndDealParameters.setFinancialSectors(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    companyAndDealParameters.setCurrencies(currencyService.getAllCurrencies());
    companyAndDealParameters.setDefaultCurrency(parameterService.getDefaultCurrency());
    companyAndDealParameters.setEditableDealCurrency(
        parameterService.getFieldsConfigurationByKey(FieldsConfigurationEnum.DEAL_CURRENCY) == null
            ||
            parameterService.getFieldsConfigurationByKey(FieldsConfigurationEnum.DEAL_CURRENCY)
                .isEditable());
    return companyAndDealParameters;

  }

  @SuppressWarnings("Duplicates")
  @Override
  public DealParameters getDealParameters() {
    DealParameters dealParams = new DealParameters();
    dealParams.setInvestmentTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTMENT_TYPE));
    dealParams.setDealQualities(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_QUALITY));
    dealParams.setOperationTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OPERATION_TYPE));
    dealParams.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    dealParams.setHotDeal(parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    dealParams.setInvestmentEntities(fundService.getFundList(""));
    dealParams.setCurrencies(parameterService.getCurrencies());
    dealParams.setSubStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SUB_STATUS));
    dealParams.setSpvs(spvService.getSpvList());
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    dealParams.setAiUsers(users);
    return dealParams;
  }

  @Override
  public DealTeamParametersDto getDealTeamParameters() {
    DealTeamParametersDto dealTeamParameter = new DealTeamParametersDto();
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    try {
      TeamDefinitionDto teamDefinitionDto = transitionWorkflowService
          .getLastWorkflowDefinition()
          .getCustomWorkflow()
          .getTeamDefinition();
      if (teamDefinitionDto != null) {
        dealTeamParameter.setTeamGroupList(teamDefinitionDto.getTeamGroupList());
      }
    } catch (WorkflowDefinitionNotFoundException ignored) {
    }
    dealTeamParameter.setAiUsers(users);
    return dealTeamParameter;
  }

  @Override
  public DealTeamParametersDto getLastDealTeamParametersByWorkflow(Long workflowId) {
    DealTeamParametersDto dealTeamParameter = new DealTeamParametersDto();
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    try {
      TeamDefinitionDto teamDefinitionDto = transitionWorkflowService
          .getLastWorkflowDefinitionById(workflowId)
          .getCustomWorkflow()
          .getTeamDefinition();
      if (teamDefinitionDto != null) {
        dealTeamParameter.setTeamGroupList(teamDefinitionDto.getTeamGroupList());
      }
    } catch (WorkflowDefinitionNotFoundException ignored) {
    }
    dealTeamParameter.setAiUsers(users);
    return dealTeamParameter;
  }

  @Override
  public SummarizedDealParameters getSummarizedDealParameters(Long companyId) {
    SummarizedDealParameters summarizedDealParameters = new SummarizedDealParameters();
    summarizedDealParameters.setFunds(getNotInvestedFunds(companyId));
    summarizedDealParameters.setInvestmentTypes(
        investmentTypeParameterRepository.findAll().stream()
            .map(parameterMapper::investmentTypeParameterToInvestmentTypeDto)
            .collect(Collectors.toList()));
    summarizedDealParameters.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    return summarizedDealParameters;
  }


  private List<FundNameDto> getNotInvestedFunds(Long companyId) {
    List<Fund> funds = fundRepository.findNotInvestedFund(companyId);
    List<FundNameDto> fundsDto = new ArrayList<>();
    for (Fund fund : funds) {
      fundsDto.add(fundMapper.fundToFundNameDto(fund));
    }
    return fundsDto;
  }

  @Override
  @Transactional
  public FinancialPortfilioParameters getPortfolioParameters() {
    FinancialPortfilioParameters param = new FinancialPortfilioParameters();
    param.setCountries(parameterService.getRegions());
    param.setSectors(parameterService.getSectors());
    param.setFinancialSector(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    param.setFinancialType(parameterService.getFinancialType());
    List<Company> companies = CollectionUtils.toList(companyRepository.findInPortfolioCompanies());
    for (Company company : companies) {
      param.getCompanies().add(companyMapper.companyToCompanyNameDto(company));
    }
    return param;
  }

  @Override
  @Transactional
  public DealFilterParametersDto getDealFilterParameters(boolean isPortfolio) {
    DealFilterParametersDto param = new DealFilterParametersDto();
    param.setCountries(parameterService.getRegions());
    param.setOffices(officeService.getOffices());
    param.setSectors(parameterService.getSectors());
    param.setAfricinvestSector(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.AFRICINVEST_SECTOR));
    param.setDealTemperature(
        parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    param.setPipelineStatusList(
        parameterService.getAllUsedPipelineStatusGroupByWorkflowDefinition());
    return param;
  }

  @Override
  @Transactional
  public ChangingStatusFieldsParameterDto getFieldValidationToChangeDealStatusParameters() {
    ChangingStatusFieldsParameterDto param = new ChangingStatusFieldsParameterDto();
    param.setCurrencies(parameterService.getCurrencies());
    param.setDealQualities(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_QUALITY));
    param.setEAndsCategories(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_CATEGORY));
    param.setLegalForms(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMPANY_LEGAL_FORM));
    param.setOperationTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OPERATION_TYPE));
    param.setHotDeal(parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    param.setSectors(parameterService.getSectors());
    param.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    return param;
  }

  @Override
  public List<InvestmentTypeDto> getInvestmentTypesParameter() {
    return investmentTypeParameterRepository.findAll().stream()
        .map(parameterMapper::investmentTypeParameterToInvestmentTypeDto)
        .collect(Collectors.toList());
  }

  @Override
  public DealOverviewParametersDto getDealOverviewParameters() {
    DealOverviewParametersDto overviewParams = new DealOverviewParametersDto();
    List<InvestmentTypeDto> investmentTypeDtos = investmentTypeParameterRepository.findAll()
        .stream().map(parameterMapper::investmentTypeParameterToInvestmentTypeDto)
        .collect(Collectors.toList());
    overviewParams.setInvestmentTypes(investmentTypeDtos);
    overviewParams.setDealQualities(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_QUALITY));
    overviewParams.setOperationTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OPERATION_TYPE));
    overviewParams.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    overviewParams.setHotDeal(
        parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    overviewParams.setFunds(fundService.getFundList(""));
    overviewParams.setCurrencies(parameterService.getCurrencies());
    overviewParams.setSubStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SUB_STATUS));
    overviewParams.setSpvs(spvService.getSpvList());
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    overviewParams.setAfricinvestSectors(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.AFRICINVEST_SECTOR));
    overviewParams.setCompanyStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMPANY_STATUS));
    overviewParams.setCountries(parameterService.getRegions());
    overviewParams.setSectors(parameterService.getSectors());
    overviewParams.setOffices(officeService.getOffices());
    overviewParams.setLegalForms(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMPANY_LEGAL_FORM));
    overviewParams.setEAndsCategories(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_CATEGORY));
    overviewParams.setMonitoringCategories(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.MONITORING_CATEGORY));
    overviewParams.setFinancialSectors(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    overviewParams.setBusinessModelType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.BUSINESS_MODEL_TYPE));
    overviewParams.setIcApprovalInstrumentTypes(
        overviewFieldsParameterService.getICApprovalInstrumentType());
    overviewParams.setInvestmentTypeEkuity(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTMENT_TYPE_EKUITY));
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    overviewParams.setAiUsers(users);
    overviewParams.setInvestmentRange(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTMENT_RANGE));
    overviewParams.setDefaultCurrency(parameterService.getDefaultCurrency());
    return overviewParams;
  }

  @Override
  @Transactional
  public DealSnapshotFilterParametersDto getDealSnapshotFilterParameters() {
    DealSnapshotFilterParametersDto param = new DealSnapshotFilterParametersDto();
    param.setOffices(officeService.getOffices());
    param.setDealTemperature(
        parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    param.setFunds(getInvestingAndFundRaisingFunds());
    param.setCustomWorkflows(workflowService.getAllCustomWorkflow());
    return param;
  }

  private List<FundNameDto> getInvestingAndFundRaisingFunds() {
    List<Fund> funds = fundRepository.findFundsByFundStatusParameterDisplayedInDealSnapshotIsTrue();
    List<FundNameDto> fundsDto = new ArrayList<>();
    for (Fund fund : funds) {
      fundsDto.add(fundMapper.fundToFundNameDto(fund));
    }
    return fundsDto;
  }

  @Override
  public DealOverviewParametersDto getDealInfoParameters() {
    DealOverviewParametersDto overviewParams = new DealOverviewParametersDto();
    overviewParams.setOperationTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.OPERATION_TYPE));
    overviewParams.setSourceTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE));
    overviewParams.setSpvs(spvService.getSpvList());
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> users = new ArrayList<>();
    for (AIUser user : allActiveUsers) {
      users.add(aiUserMapper.aiUsertoAIUserDto(user));
    }
    overviewParams.setAiUsers(users);
    return overviewParams;
  }

  @Override
  @jakarta.transaction.Transactional
  public CertificationParametersDto getCertificationParameters(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        CertificationParametersDto parameters = new CertificationParametersDto();
        parameters.setAffiliates(getAffiliatesParam(deal.getCompany()));
        return parameters;
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  private List<AffiliateNameDto> getAffiliatesParam(Company company) {
    List<AffiliateNameDto> param = new ArrayList<>();
    Set<Affiliate> affiliates = company.getAffiliates();
    for (Affiliate affiliate : affiliates) {
      param.add(affiliateMapper.affiliateToAffiliateNameDto(affiliate));
    }
    return param;
  }

  @Override
  @jakarta.transaction.Transactional
  public CoInvestorParametersDto getCoInvestorParameters() {
    CoInvestorParametersDto coInvestorParametersDto = new CoInvestorParametersDto();
    coInvestorParametersDto.setCurrencies(parameterService.getCurrencies());
    coInvestorParametersDto.setInstruments(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COINESTOR_INSTRUMENT));
    return coInvestorParametersDto;
  }


  @Override
  @jakarta.transaction.Transactional
  public EnhancementParametersDto getEnhancementParameters() {
    EnhancementParametersDto parameters = new EnhancementParametersDto();
    parameters.setEnhancementTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ENHANCEMENT_TYPE));
    return parameters;
  }

  @Override
  @jakarta.transaction.Transactional
  public RiskRatingParametersDto getRiskRatingParameters() {
    RiskRatingParametersDto parameters = new RiskRatingParametersDto();
    parameters.setLevels(parameterTypesService.getCollectionByType(ParameterTypeEnum.RISK_LEVEL));
    return parameters;
  }


  @Override
  @jakarta.transaction.Transactional
  public IncidentParametersDto getIncidentParameters() {
    IncidentParametersDto incidentParameters = new IncidentParametersDto();
    incidentParameters.setIncidentsSeverities(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INCIDENT_SEVERITY));
    incidentParameters.setTypesOfIncidents(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INCIDENT_TYPE));
    return incidentParameters;
  }

  @Override
  @jakarta.transaction.Transactional
  public AffiliateParametersDto getAffiliateParameters() {
    AffiliateParametersDto affiliateParameters = new AffiliateParametersDto();
    List<AfricinvestEntityDto> users = userRepository
        .findAllActive()
        .stream()
        .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto)
        .toList();
    List<AfricinvestEntityDto> contacts = contactRepository
        .findAll()
        .stream()
        .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto)
        .toList();
    List<AfricinvestEntityDto> boardMembers = ImmutableList.<AfricinvestEntityDto>builder()
        .addAll(users)
        .addAll(contacts)
        .build();

    affiliateParameters.setBoardMembers(boardMembers);

    return affiliateParameters;
  }

  @Override
  public List<ParameterDto> getDealSourceParameters() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_SOURCE_TYPE);

  }
}
