package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.impactData.AccidentIndicator;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.dto.parameter.configurationTree.*;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import com.africinvest.erp.dto.receivable.ReceivableTypeParamDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.FundStatusParameterRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Parameter.*;
import com.africinvest.erp.service.edm.IEdmInvestorPortalService;
import com.africinvest.erp.service.impl.position.PositionCalculationService;
import com.africinvest.erp.service.positionFieldsConfig.IPositionFieldsTransactionConfigService;
import com.africinvest.erp.service.timeSheet.ITimeSheetService;
import java.util.ArrayList;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

/**
 * ConfigurationTree service implementation
 */

@Service
@RequiredArgsConstructor
public class ConfigurationTreeServiceImpl implements IConfigurationTreeService {

  final IParameterService paramService;
  final IOverviewFieldsParameterService overviewFieldsParameterService;
  final ICommitteeParameterService committeeParameterService;
  final IForexService forexService;
  final IRegionService regionService;
  final ISectorService sectorService;
  final ICurrencyService currencyService;
  final IOfficeService officeService;
  final AccidentIndicatorRepository accidentIndicatorRepository;
  final IInvestementCashflowTypeService investementCashflowTypeService;
  final IInvestorCashflowTypeService investorCashflowTypeService;
  final IEdmInvestorPortalService edmInvestorPortalService;
  final IUnitService unitService;
  final ITimeSheetService timeSheetService;
  private final ICompanyParameterService companyParameterService;
  private final MeetingCategoryService meetingCategoryService;
  private final FundStatusParameterRepository fundStatusParameterRepository;
  private final ParameterMapper parameterMapper;
  private final ImpactDataMapper impactDataMapper;
  private final IParameterTypesService parameterTypesService;
  private final IOtherGovernorateService otherGovernorateService;
  private final IGrantBenefitNameTypeService grantBenefitNameTypeService;
  private final IConfigurationTreeSaveService configurationTreeSaveService;
  private final IPushNotificationService pushNotificationService;
  private final SessionBean sessionBean;
  private final CashflowFieldsRepository cashflowFieldsRepository;
  private final CashflowConfigurationParametersMapper  cashflowConfigurationParametersMapper;
  private Long lastTreeUpdateDate = System.currentTimeMillis();
  private final IPositionFieldsTransactionConfigService positionFieldsTransactionConfigService;
  private final PositionCalculationService  positionCalculationService;
    private final EntityManager entityManager;

  @Override
  @Transactional
  public ConfigurationTreeDto getConfigrationTree() {
    ConfigurationTreeDto config = new ConfigurationTreeDto();
    config.setGeneralParameters(getGeneralParameters());
    config.setRelationTree(getRelationTree());
    config.setContactTreeDto(getContactTree());
    config.setStatusTreeDto(getStatusTree());
    config.setCashflowTreeDto(getCashflowTreeDto());
    config.setPositionTreeDto(getPositionTreeDto());
    config.setDealStructureTreeDto(getDealStructureTreeDto());
    config.setCompanyTreeDto(getCompanyTreeDto());
    config.setEsgTreeDto(getESGTree());
    config.setInvestorTreeDto(getInvestorTree());
    config.setFundTreeDto(getFundTree());
    config.setDealTreeDto(getDealTree());
    config.setCurrencyTreeDto(getCurrencyTree());
    config.setDocumentTreeDto(getDocumentTree());
    config.setWorkTreeDto(getWorkTree());
    config.setUserTreeDto(getUserTree());
    config.setMetricsTreeDto(getMetricsTree());
    config.setCommitteeTreeDto(getCommitteeTree());
    config.setMissionTreeDto(getMissionTree());

    config.setDefaultParameterConfigurations(
        (ArrayList<DefaultParameterConfigurationDto>) paramService.getDefaultParametersconfiguration());
    config.setProjectTreeDto(getProjectTree());
    config.setGrantTreeDto(getGrantTree());
    return config;
  }

  @Override
  @Transactional
  public ConfigurationTreeDto saveConfigurationTree(ConfigurationTreeDto tree) {
    configurationTreeSaveService.saveParameters(tree);
    ConfigurationTreeDto configurationTreeDto = getConfigrationTree();
    lastTreeUpdateDate = System.currentTimeMillis();
    this.sendUpdateNotificationToAllUsers();



      if(tree.getDeletedCashflowField() != null && ! tree.getDeletedCashflowField().isEmpty()){
          entityManager.flush();
          entityManager.clear();
        positionCalculationService.reCalculatePositionsAfterCashflowFieldsDisabled();

    }
    return configurationTreeDto;
  }

  @Transactional
  public void sendUpdateNotificationToAllUsers() {
    this.pushNotificationService.pushToUserAfterTransactionCommit(sessionBean.getUserId() + QuestAppTypeEnum.ERP.toString(),
        "refreshParameters", "");
    this.pushNotificationService.broadcastAfterTransactionCommit(sessionBean.getUser(),
        "refreshParameters");
  }

  private GeneralParametersDto getGeneralParameters() {
    GeneralParametersDto generalParameters = new GeneralParametersDto();
    generalParameters.setRegions((ArrayList<RegionDto>) regionService.getAllRegions());
    generalParameters.setOffices((ArrayList<OfficeDto>) officeService.getAllOffices());
    generalParameters.setActivityTypes(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ACTIVITY_TYPE));
    return generalParameters;
  }

  private RelationTreeDto getRelationTree() {
    RelationTreeDto relationTreeDto = new RelationTreeDto();
    relationTreeDto.setRelationRole(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.RELATION_ROLE));
    relationTreeDto.setRelationType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.RELATION_TYPE));

    relationTreeDto.setBidirectionalRelations((ArrayList<BidirectionalRelationParameterDto>)
        paramService.getBidirectionalRelationParameters());

    return relationTreeDto;
  }

  private ContactTreeDto getContactTree() {
    ContactTreeDto contactTreeDto = new ContactTreeDto();
    contactTreeDto.setContactType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CONTACT_TYPE));
    contactTreeDto.setContactImportance(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CONTACT_IMPORTANCE));
    contactTreeDto.setLinkedTo((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.CONTACT_LINKEDTO));
    contactTreeDto.setOtherCompanyType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.OTHER_COMPANY_TYPE));
    contactTreeDto.setPhoneNumberType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PHONE_NUMBER_TYPE));
    contactTreeDto.setAddressType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ADDRESS_TYPE));
    contactTreeDto.setEmailType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.EMAIL_TYPE));
    contactTreeDto.setContactJob(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                ParameterTypeEnum.CONTACT_JOB)
            .stream().filter(param -> !param.getValue().equals("Other"))
            .collect(Collectors.toList()));
    contactTreeDto.setNationality((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.CONTACT_NATIONALITY));
    return contactTreeDto;
  }

  private StatusTreeDto getStatusTree() {
    StatusTreeDto statusTreeDto = new StatusTreeDto();
    statusTreeDto.setDealStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_STATUS));
    statusTreeDto.setFundStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FUND_STATUS));
    statusTreeDto.setCompanyStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMPANY_STATUS));
    statusTreeDto.setContactStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CONTACT_STATUS));
    statusTreeDto.setInvestorStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INVESTOR_STATUS));
    statusTreeDto.setFundStatusParameters(fundStatusParameterRepository.findAll().stream()
        .map(parameterMapper::fundStatusParameterToFundStatusParameterDto).toList());
    return statusTreeDto;
  }

  private CashflowTreeDto getCashflowTreeDto() {
    CashflowTreeDto cashflowTreeDto = new CashflowTreeDto();
    cashflowTreeDto.setCashflowStage(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CASHFLOW_STAGE));
    cashflowTreeDto.setInvestmentRate(
            (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                    ParameterTypeEnum.INVESTMENT_RATE));
    /** Investement cashflow types**/
    cashflowTreeDto.setInvestementCashflowType(
        (ArrayList<InvestementCashflowTypeDto>) investementCashflowTypeService
            .getAllInvestementCashflowTypes());
    /** Investor cashflow types**/
    cashflowTreeDto.setInvestorCashflowType(
        (ArrayList<InvestorCashflowTypeDto>) investorCashflowTypeService
            .getAllInvestorCashflowTypes());
      cashflowTreeDto.setCashflowFields(new ArrayList<>(cashflowFieldsRepository.findByActiveTrueOrderBySortRankAsc()
              .stream().map( cashflowConfigurationParametersMapper:: cashflowFieldsToCashflowFieldsDto).toList())

      );

    cashflowTreeDto.setOptionsCashflow(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.OPTIONS_CASHFLOW));
    return cashflowTreeDto;
  }

  private PositionTreeDto getPositionTreeDto() {
      PositionTreeDto positionTreeDto = new PositionTreeDto();
      positionTreeDto.setPositionFields((ArrayList<PositionFieldsDto>) positionFieldsTransactionConfigService.getActivePositionFields()
      );
      return positionTreeDto;
  }

  private DealStructureTreeDto getDealStructureTreeDto() {
    DealStructureTreeDto dealStructureTreeDto = new DealStructureTreeDto();
    dealStructureTreeDto.setDealInfoParams(
        (ArrayList<OtherParameterDto>) companyParameterService.getOtherParamBySection(
            ParameterSectionEnum.DEAL_INFO));
    dealStructureTreeDto.setCompanyKey(
        (ArrayList<CompanyKeyDateParameterDto>) companyParameterService.getCompanyKeyDate());
    dealStructureTreeDto.setIcApproval(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.IC_APPROVAL));
    dealStructureTreeDto.setKeyFigures(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.KEY_FIGURES));
    dealStructureTreeDto.setMainTerms(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.MAIN_TERMS));
    dealStructureTreeDto.setCashInCashOut(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CASH_IN_OUT));
    dealStructureTreeDto.setValuationAtEntry(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.VALUATION_AT_ENTRY));
    dealStructureTreeDto.setCompanyProfileParams(
        (ArrayList<OtherParameterDto>) companyParameterService.getOtherParamBySection(
            ParameterSectionEnum.COMPANY_PROFILE));
    return dealStructureTreeDto;
  }

  private CompanyTreeDto getCompanyTreeDto() {
    CompanyTreeDto companyTreeDto = new CompanyTreeDto();
    companyTreeDto.setCompanyLegalForm(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMPANY_LEGAL_FORM));
    companyTreeDto.setAlertType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ALERT_TYPE));
    companyTreeDto.setExitType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.EXIT_TYPE));
    companyTreeDto.setBusinessModelType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.BUSINESS_MODEL_TYPE));
    companyTreeDto.setFinancialSector(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FINANCIAL_SECTOR));
    companyTreeDto.setFinancialType((ArrayList<FinancialTypeDto>) paramService.getFinancialType());
    companyTreeDto.setFinancialStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FINANCIAL_STATUS));
    companyTreeDto.setMeetingType(
        (ArrayList<MeetingCategoryDto>) meetingCategoryService.getAllActiveCategories());
    companyTreeDto.setMonitoringCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.MONITORING_CATEGORY));
    companyTreeDto.setPayableType(
        (ArrayList<ReceivableTypeParamDto>) paramService.getPayableType());
    companyTreeDto.setSectors((ArrayList<SectorDto>) sectorService.getAllSectors());
    companyTreeDto.setShareholdingType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.SHAREHOLDING_TYPE));
    companyTreeDto.setReceivableType(
        (ArrayList<ReceivableTypeParamDto>) paramService.getReceivableTypeParams());
    companyTreeDto.setStatusReceivablePayment(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.STATUS_RECEIVABLE_PAYMENT));
    companyTreeDto.setStatusReceivableValidation(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.STATUS_RECEIVABLE_VALIDATION));
    companyTreeDto.setCommitteeDecision(
        (ArrayList<CommitteeDecisionParameterDto>) committeeParameterService.getCommitteeDecisionParameter());

    companyTreeDto.setMainReason(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.MAIN_REASON));

    companyTreeDto.setCommitteeStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMMITTEE_STATUS));

    companyTreeDto.setDealCompanyType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_COMPANY_TYPE));

    return companyTreeDto;
  }

  private ESGTreeDto getESGTree() {
    ESGTreeDto esgTreeDto = new ESGTreeDto();
    esgTreeDto.setEnhancementType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ENHANCEMENT_TYPE));
    esgTreeDto.setESGAssessment((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.ESG_ASSESSMENT));
    esgTreeDto.setESGCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ESG_CATEGORY));
    esgTreeDto.setESGStandardPerformance(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ESG_STANDERD_PERFORMANCE));
    esgTreeDto.setIncidentSeverity(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INCIDENT_SEVERITY));
    esgTreeDto.setIncidentType((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.INCIDENT_TYPE));
    esgTreeDto.setSeverityESGAp((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.SEVERITY_ESG_AP));
    esgTreeDto.setRiskLevels(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.RISK_LEVEL));
    esgTreeDto.setCompletionIndicator(
        (ArrayList<SynonymParameterDto>) paramService.getCompletionIndicator());
    esgTreeDto.setPercentRealization(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PERCENT_REALIZATION));
    esgTreeDto.setActionPlanStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ACTION_PLAN_STATUS));
    esgTreeDto.setScoring(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ESG_SCORING));
    esgTreeDto.setGrade(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ESG_GRADE));
    for (AccidentIndicator accidentIndicator : accidentIndicatorRepository
        .findByDefaultTypeTrueOrderBySortRankAsc()) {
      esgTreeDto.getAccidentIndicator()
          .add(impactDataMapper.accidentIndicatorToParameterDto(accidentIndicator));
    }

    esgTreeDto.setActionPlanCategory(
        (ArrayList<ActionPlanCategoryParameterDto>) paramService.getActionPlanCategories());

    esgTreeDto.setResponsible(
        (ArrayList<ParameterDto>) parameterTypesService
            .getCollectionByType(ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE)
            .stream()
            .filter(param -> !param.getValue().equals("Other"))
            .collect(Collectors.toList())
    );

    esgTreeDto.setQuarterProgress(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ACTION_PLAN_QUARTER_PROGRESS));

    esgTreeDto.setSiteCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ESG_SITE_CATEGORY));

    return esgTreeDto;
  }

  private InvestorTreeDto getInvestorTree() {
    InvestorTreeDto investorTreeDto = new InvestorTreeDto();
    investorTreeDto.setVehicleType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.VEHICLE_TYPE));
    investorTreeDto.setInvestorCashflowType(
        (ArrayList<InvestorCashflowTypeDto>) investorCashflowTypeService.getAllInvestorCashflowTypes());
    investorTreeDto.setInvestorCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INVESTOR_CATEGORY));
    investorTreeDto.setKycRisk(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.KYC_RISK));
    return investorTreeDto;
  }

  private FundTreeDto getFundTree() {
    FundTreeDto fundTreeDto = new FundTreeDto();
    fundTreeDto.setEmploymentRatio(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.EMPLOYMENT_RATIO));
    fundTreeDto.setTaxRatio(
            (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                    ParameterTypeEnum.TAX_RATIO));
    fundTreeDto.setOffCatalogMaxEmploymentRatio(
              (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                      ParameterTypeEnum.OFF_CATALOG_MAX_EMPLOYMENT_RATIO));
    fundTreeDto.setFreeMaxEmploymentRatio(
            (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                    ParameterTypeEnum.FREE_MAX_EMPLOYMENT_RATIO));
    fundTreeDto.setOcaMaxEmploymentRatio(
            (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                    ParameterTypeEnum.OCA_MAX_EMPLOYMENT_RATIO));
    fundTreeDto.setOcaCatalogMaxEmploymentRatio(
            (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                    ParameterTypeEnum.OCA_CATALOG_MAX_EMPLOYMENT_RATIO));

    fundTreeDto.setFundType(
              (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
                      ParameterTypeEnum.FUND_TYPE));

    fundTreeDto.setLegalForm(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.LEGAL_FORM));
    fundTreeDto.setClosingType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CLOSING_TYPE));
    fundTreeDto.setFundRaisingStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FUND_RAISING_STATUS));
    fundTreeDto.setValuationMethod(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.VALUATION_METHOD));
    fundTreeDto.setEventType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.EVENT_TYPE));
    fundTreeDto.setFundMeetingType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FUND_MEETING_TYPE));

    return fundTreeDto;
  }

  private DealTreeDto getDealTree() {
    DealTreeDto dealTreeDto = new DealTreeDto();
    dealTreeDto.setDealRoleRelation(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_ROLE_RELATION));
    dealTreeDto.setDealSourceType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_SOURCE_TYPE));
    dealTreeDto.setDealSubStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_SUB_STATUS));
    dealTreeDto.setProbabilityOfClosing(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PROBABILITY_OF_CLOSING));
    dealTreeDto.setDealQuality(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_QUALITY));
    dealTreeDto.setInvestmentType((ArrayList<InvestmentTypeDto>) paramService.getInvestmentTypes());
    dealTreeDto.setInvestmentTypeEkuity(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INVESTMENT_TYPE_EKUITY));
    dealTreeDto.setIcApprovalInstrumentType(
        (ArrayList<ICApprovalInstrumentTypeDto>) overviewFieldsParameterService.getICApprovalInstrumentType());
    dealTreeDto.setOperationType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.OPERATION_TYPE));
    dealTreeDto.setStageAtEntry((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.STAGE_AT_ENTRY));
    dealTreeDto.setTemperature(
        (ArrayList<OrderedParameterDto>) paramService.getOrderedCollectionByType(
            ParameterTypeEnum.HOT_DEAL));
    dealTreeDto.setHotDeal((ArrayList<OrderedParameterDto>) paramService.getOrderedCollectionByType(
        ParameterTypeEnum.HOT_DEAL));
    dealTreeDto.setAfricinvestSector(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.AFRICINVEST_SECTOR));
    dealTreeDto.setFeesClassification(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.FEES_CLASSIFICATION));
    dealTreeDto.setExit((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.EXIT));
    dealTreeDto.setCoInvestorInstrument(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COINESTOR_INSTRUMENT));
    dealTreeDto.setDealStakeholderRole(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE));
    dealTreeDto.setInvestmentRange(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INVESTMENT_RANGE));
    dealTreeDto.setFundRole((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.FUND_ROLE));
    dealTreeDto.setFeesSubType((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.FEES_SUB_TYPE));
    return dealTreeDto;
  }

  private CurrencyTreeDto getCurrencyTree() {
    CurrencyTreeDto currencyTreeDto = new CurrencyTreeDto();
    currencyTreeDto.setCurrencies((ArrayList<CurrencyDto>) currencyService.getAllCurrencies());
    currencyTreeDto.setCurrencyConfig(currencyService.getCurrencyConfiguration());
    currencyTreeDto.setForex((ArrayList<ForexDto>) forexService.getAllForex());
    return currencyTreeDto;
  }

  private DocumentTreeDto getDocumentTree() {
    DocumentTreeDto documentTreeDto = new DocumentTreeDto();
    documentTreeDto.setDocumentsCategorie(
        (ArrayList<EdmCategoryDto>) edmInvestorPortalService.getCategories());
    return documentTreeDto;
  }

  private WorkTreeDto getWorkTree() {
    WorkTreeDto workTreeDto = new WorkTreeDto();
    workTreeDto.setWorkCategories(
        (ArrayList<WorkCategoryDto>) timeSheetService.getWorkCategories());
    workTreeDto.setMaximumHoursWorkingPerDay(paramService.getMaximumHoursWorkingperDay());
    return workTreeDto;
  }

  private UserTreeDto getUserTree() {
    UserTreeDto userTreeDto = new UserTreeDto();
    userTreeDto.setUserPositions(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.USER_POSITION));

    userTreeDto.setUserSubSidiaries(
        (ArrayList<SubsidiaryParmeterDto>) paramService.getSubsidiaryParamaters());
    return userTreeDto;
  }

  private MetricsTreeDto getMetricsTree() {
    MetricsTreeDto metricsTreeDto = new MetricsTreeDto();
    metricsTreeDto.setUnits((ArrayList<UnitDto>) unitService.getUnitList());
    metricsTreeDto.setScenarios(
        (ArrayList<OrderedParameterDto>) paramService.getOrderedCollectionByType(
            ParameterTypeEnum.DELIVERABLE_SCENARIO));
    metricsTreeDto.setCategories(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.METRIC_CATEGORY));
    metricsTreeDto.setMetricLevels(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.METRIC_LEVEL));
    metricsTreeDto.setMetricQuantityTypes(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.METRIC_QUANTITY_TYPE));
    return metricsTreeDto;
  }

  private CommitteeTreeDto getCommitteeTree() {
    CommitteeTreeDto committeeTreeDto = new CommitteeTreeDto();
    committeeTreeDto.setCommitteeMembers(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMMITTEE_MEMBER));
    committeeTreeDto.setCommitteeMeetingType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMMITTEE_MEMBER_TYPE));
    committeeTreeDto.setExecutiveCommitteeTitle(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.EXECUTIVE_COMMITTEE_TITLE));
    committeeTreeDto.setCommitteeLocations(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.COMMITTEE_LOCATION));
    return committeeTreeDto;
  }

  private MissionTreeDto getMissionTree() {
    MissionTreeDto missionTreeDto = new MissionTreeDto();
    missionTreeDto.setTransportReservationType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.TRANSPORT_RESERVATION_TYPE));
    missionTreeDto.setOtherReservationType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.OTHER_RESERVATION_TYPE));
    missionTreeDto.setTimePreference(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.TIME_PREFERENCE));
    missionTreeDto.setClassPreference(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.CLASS_PREFERENCE));
    missionTreeDto.setBudgetCategories(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.BUDGET_CATEGORIES));
    missionTreeDto.setReservationStatus(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.MISSION_RESERVATION_STATUS));
    missionTreeDto.setPaymentMethods(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PAYMENT_METHOD));
    return missionTreeDto;
  }

  private ProjectTreeDto getProjectTree() {
    ProjectTreeDto projectTreeDto = new ProjectTreeDto();
    projectTreeDto.setNatureOfInvestment((ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
        ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT));
    projectTreeDto.setProjectSector(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PROJECT_SECTOR));
    projectTreeDto.setActivity(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PROJECT_ACTIVITY));
    projectTreeDto.setProjectRegions((ArrayList<OtherGovernorateDto>) otherGovernorateService.getAllGovernorates());
    return projectTreeDto;
  }

  private GrantTreeDto getGrantTree() {
    GrantTreeDto grantTreeDto = new GrantTreeDto();
    grantTreeDto.setBenefitName((ArrayList<BenefitNameTypeDto>) grantBenefitNameTypeService.getAllBenefitNames());
    grantTreeDto.setRegionalDevelopmentGrantType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE));
    grantTreeDto.setEconomicPerformanceGrantType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE));
    grantTreeDto.setEconomicPerformanceGrantCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY));
    grantTreeDto.setEconomicPerformanceGrantCompanyType(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE));
    grantTreeDto.setPrioritySectorsGrantCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY));
    grantTreeDto.setEconomicSectorsGrantCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY));
    grantTreeDto.setNationalInterestProjectGrantCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY));
    grantTreeDto.setSustainableDevelopmentGrantCategory(
        (ArrayList<ParameterDto>) parameterTypesService.getCollectionByType(
            ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY));
    return grantTreeDto;
  }


  @Override
  public Boolean needsAnUpdate(Long date) {
    return date < lastTreeUpdateDate;
  }


}
