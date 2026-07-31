package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.position.PositionFieldsMapper;
import com.africinvest.erp.domain.committee.CommitteeOperation;
import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.deliverable.TemplateDefaultAllocation;
import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.receivable.ReceivableAndInvestmentCashflowTypeMatching;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.TemplateAllocationDto;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.dto.parameter.configurationTree.*;
import com.africinvest.erp.dto.receivable.ReceivableTypeParamDto;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.committee.CommitteeOperationRepository;
import com.africinvest.erp.repository.company.CommitteeDecisionParameterRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.deliverable.TemplateDefaultAllocationRepository;
import com.africinvest.erp.repository.esg.ActionPlanCategoryParameterRepository;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.receivable.ReceivableAndInvestmentCashflowTypeMatchingRepository;
import com.africinvest.erp.service.Cashflow.CashflowFieldsService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.ITemplateAffectationService;
import com.africinvest.erp.service.Parameter.*;
import com.africinvest.erp.service.UserManagement.IMetricOperationsService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.timeSheet.ITimeSheetService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.apache.commons.text.CaseUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class ConfigurationTreeSaveServiceImpl implements IConfigurationTreeSaveService {

  final IForexService forexService;
  final IRegionService regionService;
  final ISectorService sectorService;
  final IOfficeService officeService;
  final AccidentIndicatorRepository accidentIndicatorRepository;
  final IInvestementCashflowTypeService investementCashflowTypeService;
  final IInvestorCashflowTypeService investorCashflowTypeService;
  final IUnitService unitService;
  final ITimeSheetService timeSheetService;
  private final MeetingCategoryService meetingCategoryService;
  private final FundStatusParameterRepository fundStatusParameterRepository;
  private final ParameterMapper parameterMapper;
  private final ImpactDataMapper impactDataMapper;
  private final ParameterRepository parameterRepository;
  private final DefaultParameterConfigurationRepository defaultParameterConfigurationRepository;
  private final IFinancialTypeSevice financialTypeService;
  private final SectorRepository sectorRepo;
  private final CurrencyRepository currencyRepo;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepo;
  private final OrderedParameterRepository orderedParameterRepository;
  private final IEdmService edmService;
  private final InvestorCashflowTypeRepository investorCashflowTypeRepo;
  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;
  private final CommitteeDecisionParameterRepository committeeDecisionParameterRepository;
  private final ActionPlanCategoryParameterRepository actionPlanCategoryParameterRepository;
  private final SynonymParameterRespository synonymParameterRespository;
  private final OtherParameterRepository otherParameterRepository;
  private final CommitteeOperationRepository committeeOperationRepository;
  private final FieldsConfigurationRepository fieldsConfigurationRepository;
  private final CommitteeMapper committeeMapper;
  private final CurrencyMapper currencyMapper;
  private final FieldsConfigurationMapper fieldsConfigurationMapper;
  private final ReceivableAndInvestmentCashflowTypeMatchingRepository receivableAndInvestmentCashflowTypeMatchingRepository;
  private final BidirectionalRelationParameterRepository bidirectionalRelationParameterRepository;
  private final IOtherGovernorateService otherGovernorateService;
  private final IGrantBenefitNameTypeService grantBenefitNameTypeService;
  private final ITemplateAffectationService templateAffectationService;
  private final TemplateDefaultAllocationRepository templateDefaultAllocationRepository;
  private final IMetricUtilsService metricUtilsService;
  private final IMetricOperationsService metricOperationsService;
  private final IConfigurationTreeOverViewFieldsSaveService configurationTreeOverViewFieldsSaveService;
  private final IConfigurationTreeDeleteService configurationTreeDeleteService;
  private final SubsidiaryParametersRepository subsidiaryParametersRepository;
  private final PositionFieldsRepository positionFieldsRepository;
  private final PositionFieldsMapper positionFieldsMapper;
  private final CashflowFieldsRepository cashflowFieldsRepository;
  private final CashflowFieldsService cashflowFieldsService;
  private final CashflowConfigurationParametersMapper cashflowConfigurationParametersMapper;


  @Transactional
  @Override
  public void saveParameters(ConfigurationTreeDto tree) {
    List<Parameter> parameters = new ArrayList<>();
    List<OrderedParameter> orderedParameters = new ArrayList<>();
    List<SynonymParameter> synonymParameters = new ArrayList<>();
    List<CommitteeDecisionParameter> committeeDecisionParameters = new ArrayList<>();
    List<ActionPlanCategoryParameter> actionPlanCategoryParameters = new ArrayList<>();
    List<InvestmentTypeParameter> investmentTypeParameters = new ArrayList<>();
    List<BidirectionalRelationParameter> bidirectionalRelationParameters = new ArrayList<>();
    List<SubsidiaryParmeter> subsidiaryParmeters = new ArrayList<>();

    saveGeneralParametersDto(tree.getGeneralParameters(), parameters);
    configurationTreeOverViewFieldsSaveService.saveConfigurableOverviewfields(tree);
    saveDealStructureTreeDto(tree.getDealStructureTreeDto(), parameters);

    saveCompanyTreeDto(tree.getCompanyTreeDto(), parameters, committeeDecisionParameters);

    saveCurrencyTreeDto(tree.getCurrencyTreeDto());

    saveCashflowTreeDto(tree.getCashflowTreeDto(), parameters);

   savePositionTreeDto(tree.getPositionTreeDto(), parameters);

    saveInvestorTreeDto(tree.getInvestorTreeDto(), parameters);

    saveStatusTreeDto(tree.getStatusTreeDto(), parameters);

    saveFundTreeDto(tree.getFundTreeDto(), parameters);

    saveEsgTreeDto(tree, synonymParameters, parameters, actionPlanCategoryParameters);

    saveContactTreeDto(tree.getContactTreeDto(), parameters);

    saveDealTreeDto(tree.getDealTreeDto(), parameters, investmentTypeParameters, orderedParameters);

    saveRelationTreeDto(tree.getRelationTree(), parameters, bidirectionalRelationParameters);

    saveMetricsTreeDto(tree.getMetricsTreeDto(), parameters, orderedParameters);

    saveCommitteeTreeDto(tree.getCommitteeTreeDto(), parameters);

    saveWorkTreeDto(tree.getWorkTreeDto(), parameters);

    //mission
    saveMissionTreeDto(tree.getMissionTreeDto(), parameters);

    saveProjectTreeDto(tree.getProjectTreeDto(), parameters);

    saveGrantTreeDto(tree.getGrantTreeDto(), parameters);

    if (tree.getDocumentTreeDto().getDocumentsCategorie() != null) {
      edmService.saveCategories(tree.getDocumentTreeDto().getDocumentsCategorie());
    }

    getParameters(tree.getUserTreeDto().getUserPositions(), ParameterTypeEnum.USER_POSITION, parameters);
    getSubsidiaryParameters(tree.getUserTreeDto().getUserSubSidiaries(), ParameterTypeEnum.USER_SUBSIDIARY, subsidiaryParmeters);

    if (tree.getDefaultParameterConfigurations() != null) {
      List<DefaultParameterConfiguration> params = new ArrayList<>();
      params.addAll(tree.getDefaultParameterConfigurations().stream()
          .map(
              parameterMapper::defaultParameterConfigurationDtoToDefaultParameterConfiguration)
          .collect(Collectors.toList()));
      defaultParameterConfigurationRepository.saveAll(params);
    }
    if (tree.getFieldsConfigurations() != null) {
      List<FieldsConfiguration> configurations;
      configurations = tree.getFieldsConfigurations().stream()
          .map(fieldsConfigurationMapper::fieldsConfigurationDtoToFieldsConfiguration)
          .collect(Collectors.toList());
      fieldsConfigurationRepository.saveAll(configurations);
    }

    parameterRepository.saveAll(parameters);

    orderedParameterRepository.saveAll(orderedParameters);

    synonymParameterRespository.saveAll(synonymParameters);

    committeeDecisionParameterRepository.saveAll(committeeDecisionParameters);

    actionPlanCategoryParameterRepository.saveAll(actionPlanCategoryParameters);

    investmentTypeParameterRepository.saveAll(investmentTypeParameters);

    bidirectionalRelationParameterRepository.saveAll(bidirectionalRelationParameters);

    subsidiaryParametersRepository.saveAll(subsidiaryParmeters);

    configurationTreeDeleteService.deleteOldTreeData(tree);
    metricOperationsService.updateMetricOperations();
  }


  public void saveGrantTreeDto(GrantTreeDto grantTreeDto, List<Parameter> parameters) {
    if (grantTreeDto.getBenefitName() != null) {
      for (BenefitNameTypeDto element : grantTreeDto.getBenefitName()) {
        grantBenefitNameTypeService.saveBenefitName(element);
      }
    }
    getParameters(grantTreeDto.getRegionalDevelopmentGrantType(), ParameterTypeEnum.REGIONAL_DEVELOPMENT_GRANT_TYPE, parameters);
    getParameters(grantTreeDto.getEconomicPerformanceGrantType(), ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_TYPE, parameters);
    getParameters(grantTreeDto.getEconomicPerformanceGrantCategory(), ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY, parameters);
    getParameters(grantTreeDto.getEconomicPerformanceGrantCompanyType(), ParameterTypeEnum.ECONOMIC_PERFORMANCE_COMPANY_TYPE, parameters);
    getParameters(grantTreeDto.getPrioritySectorsGrantCategory(), ParameterTypeEnum.PRIORITY_SECTORS_GRANT_CATEGORY, parameters);
    getParameters(grantTreeDto.getEconomicSectorsGrantCategory(), ParameterTypeEnum.ECONOMIC_SECTORS_GRANT_CATEGORY, parameters);
    getParameters(grantTreeDto.getNationalInterestProjectGrantCategory(), ParameterTypeEnum.NATIONAL_INTEREST_PROJECT_GRANT_CATEGORY,
        parameters);
    getParameters(grantTreeDto.getSustainableDevelopmentGrantCategory(), ParameterTypeEnum.SUSTAINABLE_DEVELOPMENT_GRANT_CATEGORY,
        parameters);
  }

  public void saveProjectTreeDto(ProjectTreeDto projectTreeDto, List<Parameter> parameters) {
    getParameters(projectTreeDto.getNatureOfInvestment(), ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT, parameters);
    getParameters(projectTreeDto.getProjectSector(), ParameterTypeEnum.PROJECT_SECTOR, parameters);
    getParameters(projectTreeDto.getActivity(), ParameterTypeEnum.PROJECT_ACTIVITY, parameters);
    if (projectTreeDto.getProjectRegions() != null) {
      for (OtherGovernorateDto element : projectTreeDto.getProjectRegions()) {
        otherGovernorateService.saveGovernorate(element);
      }
    }
  }

  public void saveMissionTreeDto(MissionTreeDto missionTreeDto, List<Parameter> parameters) {
    getParameters(missionTreeDto.getTransportReservationType(), ParameterTypeEnum.TRANSPORT_RESERVATION_TYPE, parameters);
    getParameters(missionTreeDto.getOtherReservationType(), ParameterTypeEnum.OTHER_RESERVATION_TYPE, parameters);
    getParameters(missionTreeDto.getTimePreference(), ParameterTypeEnum.TIME_PREFERENCE, parameters);
    getParameters(missionTreeDto.getClassPreference(), ParameterTypeEnum.CLASS_PREFERENCE, parameters);
    getParameters(missionTreeDto.getBudgetCategories(), ParameterTypeEnum.BUDGET_CATEGORIES, parameters);
    getParameters(missionTreeDto.getReservationStatus(), ParameterTypeEnum.MISSION_RESERVATION_STATUS, parameters);
    getParameters(missionTreeDto.getPaymentMethods(), ParameterTypeEnum.PAYMENT_METHOD, parameters);
  }

  public void saveWorkTreeDto(WorkTreeDto workTreeDto, List<Parameter> parameters) {
    if (workTreeDto.getMaximumHoursWorkingPerDay() != null) {
      ParameterDto elmt = workTreeDto.getMaximumHoursWorkingPerDay();
      elmt.setType(ParameterTypeEnum.TIMESHEET_MAX_HOURS_WORKING_PER_DAY);
      parameters.add(parameterMapper.parameterDtoToParameter(elmt));
    }

    if (workTreeDto.getWorkCategories() != null) {
      timeSheetService.saveWorkCategories(workTreeDto.getWorkCategories());
    }
  }

  public void saveCommitteeTreeDto(CommitteeTreeDto committeeTreeDto, List<Parameter> parameters) {
    getParameters(committeeTreeDto.getCommitteeMembers(), ParameterTypeEnum.COMMITTEE_MEMBER, parameters);

    getParameters(committeeTreeDto.getExecutiveCommitteeTitle(), ParameterTypeEnum.EXECUTIVE_COMMITTEE_TITLE, parameters);
    List<CommitteeOperation> committeeOperations = new ArrayList<>();
    for (ParameterDto element : committeeTreeDto.getCommitteeMeetingType()) {
      element.setType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE);
      Parameter param = parameterRepository.save(parameterMapper.parameterDtoToParameter(element));
      CommitteeOperation committeeOperation = committeeOperationRepository
          .findByActiveTrueAndCommitteeMeetingType_Id(param.getId()) != null
          ? committeeOperationRepository.findByActiveTrueAndCommitteeMeetingType_Id(param.getId())
          : new CommitteeOperation();
      committeeOperation.setLabel("Edit " + element.getValue());
      committeeOperation.setOperation(
          "Edit" + CaseUtils.toCamelCase(element.getValue(), true, ' '));
      committeeOperation.setCommitteeMeetingType(param);
      committeeOperation.setActive(element.isActive());
      committeeOperations.add(committeeOperation);
    }
    committeeOperationRepository.saveAll(committeeOperations);

    getParameters(committeeTreeDto.getCommitteeLocations(), ParameterTypeEnum.COMMITTEE_LOCATION, parameters);
  }

  public void saveMetricsTreeDto(MetricsTreeDto metricsTreeDto, List<Parameter> parameters, List<OrderedParameter> orderedParameters) {
    getParameters(metricsTreeDto.getMetricLevels(), ParameterTypeEnum.METRIC_LEVEL, parameters);
    getParameters(metricsTreeDto.getMetricQuantityTypes(), ParameterTypeEnum.METRIC_QUANTITY_TYPE, parameters);
    for (OrderedParameterDto element : metricsTreeDto.getScenarios()) {
      element.setType(ParameterTypeEnum.DELIVERABLE_SCENARIO);
      orderedParameters.add(
          parameterMapper.orderedParameterDtoToOrderedParameter(element));
    }
    getParameters(metricsTreeDto.getCategories(), ParameterTypeEnum.METRIC_CATEGORY, parameters);
    if (!metricsTreeDto.getUnits().isEmpty()) {
      unitService.saveUnitList(metricsTreeDto.getUnits());
    }

    if (!metricsTreeDto.getCategories().isEmpty()) {
      for (ParameterDto category : metricsTreeDto.getCategories()) {
        Parameter categoryParam = metricUtilsService.getExistingParameterFromStringCategory(category.getValue());
        if (categoryParam != null) {
          TemplateDefaultAllocation templateDefaultAffectation = templateDefaultAllocationRepository.findFirstByCategoryParam(
              categoryParam);
          if (templateDefaultAffectation == null) {
            TemplateAllocationDto templateAllocationDto = new TemplateAllocationDto();
            this.templateAffectationService.saveTemplateRules(category.getValue(), templateAllocationDto);
          }
        }
      }
    }
  }

  public void saveRelationTreeDto(RelationTreeDto relationTreeDto, List<Parameter> parameters,
      List<BidirectionalRelationParameter> bidirectionalRelationParameters) {
    getParameters(relationTreeDto.getRelationRole(), ParameterTypeEnum.RELATION_ROLE, parameters);
    getParameters(relationTreeDto.getRelationType(), ParameterTypeEnum.RELATION_TYPE, parameters);
    for (BidirectionalRelationParameterDto element : relationTreeDto
        .getBidirectionalRelations()) {
      element.setType(ParameterTypeEnum.BIDIRECTIONAL_RELATION);
      BidirectionalRelationParameter relation = parameterMapper
          .bidirectionalRelationParameterDtoToBidirectionalRelationParameter(element);
      bidirectionalRelationParameters.add(relation);
    }
  }

  public void saveDealTreeDto(DealTreeDto dealTreeDto, List<Parameter> parameters, List<InvestmentTypeParameter> investmentTypeParameters,
      List<OrderedParameter> orderedParameters) {
    getParameters(dealTreeDto.getDealQuality(), ParameterTypeEnum.DEAL_QUALITY, parameters);
    getParameters(dealTreeDto.getDealRoleRelation(), ParameterTypeEnum.DEAL_ROLE_RELATION, parameters);
    getParameters(dealTreeDto.getDealSourceType(), ParameterTypeEnum.DEAL_SOURCE_TYPE, parameters);
    getParameters(dealTreeDto.getDealSubStatus(), ParameterTypeEnum.DEAL_SUB_STATUS, parameters);
    getParameters(dealTreeDto.getExit(), ParameterTypeEnum.EXIT, parameters);
    getParameters(dealTreeDto.getFundRole(), ParameterTypeEnum.FUND_ROLE, parameters);

    getParameters(dealTreeDto.getInvestmentTypeEkuity(), ParameterTypeEnum.INVESTMENT_TYPE_EKUITY, parameters);
    for (InvestmentTypeDto element : dealTreeDto.getInvestmentType()) {
      element.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
      InvestmentTypeParameter investmentType = parameterMapper.investmentTypeDtoToInvestmentTypeParameter(
          element);
      investmentTypeParameters.add(investmentType);

    }

    getParameters(dealTreeDto.getOperationType(), ParameterTypeEnum.OPERATION_TYPE, parameters);
    getParameters(dealTreeDto.getProbabilityOfClosing(), ParameterTypeEnum.PROBABILITY_OF_CLOSING, parameters);

    getParameters(dealTreeDto.getStageAtEntry(), ParameterTypeEnum.STAGE_AT_ENTRY, parameters);

    getParameters(dealTreeDto.getAfricinvestSector(), ParameterTypeEnum.AFRICINVEST_SECTOR, parameters);
    for (OrderedParameterDto element : dealTreeDto.getTemperature()) {
      element.setType(ParameterTypeEnum.HOT_DEAL);
      orderedParameters.add(parameterMapper.orderedParameterDtoToOrderedParameter(element));
    }
    for (OrderedParameterDto element : dealTreeDto.getHotDeal()) {
      element.setType(ParameterTypeEnum.HOT_DEAL);
      orderedParameters.add(parameterMapper.orderedParameterDtoToOrderedParameter(element));
    }
    getParameters(dealTreeDto.getFeesClassification(), ParameterTypeEnum.FEES_CLASSIFICATION, parameters);
    getParameters(dealTreeDto.getFeesSubType(), ParameterTypeEnum.FEES_SUB_TYPE, parameters);
    getParameters(dealTreeDto.getCoInvestorInstrument(), ParameterTypeEnum.COINESTOR_INSTRUMENT, parameters);
    getParameters(dealTreeDto.getDealStakeholderRole(), ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE, parameters);
    getParameters(dealTreeDto.getInvestmentRange(), ParameterTypeEnum.INVESTMENT_RANGE, parameters);
  }

  public void getParameters(Collection<ParameterDto> dealTreeDto, ParameterTypeEnum dealQuality, List<Parameter> parameters) {
    if(dealTreeDto != null)
    {
      for (ParameterDto element : dealTreeDto) {
        element.setType(dealQuality);
        parameters.add(parameterMapper.parameterDtoToParameter(element));
      }
    }

  }

  public void getSubsidiaryParameters(Collection<SubsidiaryParmeterDto> dealTreeDto, ParameterTypeEnum dealQuality,
      List<SubsidiaryParmeter> parameters) {
    for (SubsidiaryParmeterDto element : dealTreeDto) {
      element.setType(dealQuality);
      parameters.add(parameterMapper.SubsidiaryParmeterDtoToSubsidiaryParmeter(element));
    }
  }

  public void saveContactTreeDto(ContactTreeDto contactTreeDto, List<Parameter> parameters) {
    getParameters(contactTreeDto.getContactImportance(), ParameterTypeEnum.CONTACT_IMPORTANCE, parameters);
    getParameters(contactTreeDto.getContactType(), ParameterTypeEnum.CONTACT_TYPE, parameters);
    getParameters(contactTreeDto.getContactJob(), ParameterTypeEnum.CONTACT_JOB, parameters);
    getParameters(contactTreeDto.getNationality(), ParameterTypeEnum.CONTACT_NATIONALITY, parameters);
    getParameters(contactTreeDto.getLinkedTo(), ParameterTypeEnum.CONTACT_LINKEDTO, parameters);
    getParameters(contactTreeDto.getOtherCompanyType(), ParameterTypeEnum.OTHER_COMPANY_TYPE, parameters);
    getParameters(contactTreeDto.getPhoneNumberType(), ParameterTypeEnum.PHONE_NUMBER_TYPE, parameters);
    getParameters(contactTreeDto.getAddressType(), ParameterTypeEnum.ADDRESS_TYPE, parameters);
    getParameters(contactTreeDto.getEmailType(), ParameterTypeEnum.EMAIL_TYPE, parameters);
  }

  public void saveEsgTreeDto(ConfigurationTreeDto tree, List<SynonymParameter> synonymParameters, List<Parameter> parameters,
      List<ActionPlanCategoryParameter> actionPlanCategoryParameters) {
    for (SynonymParameterDto element : tree.getEsgTreeDto().getCompletionIndicator()) {
      element.setType(ParameterTypeEnum.COMPLETION_INDICATOR);
      synonymParameters.add(
          parameterMapper.synonymParameterDtoToSynonymParameter(element));
    }
    getParameters(tree.getEsgTreeDto().getEnhancementType(), ParameterTypeEnum.ENHANCEMENT_TYPE, parameters);
    getParameters(tree.getEsgTreeDto().getESGAssessment(), ParameterTypeEnum.ESG_ASSESSMENT, parameters);
    getParameters(tree.getEsgTreeDto().getESGCategory(), ParameterTypeEnum.ESG_CATEGORY, parameters);
    getParameters(tree.getEsgTreeDto().getIncidentSeverity(), ParameterTypeEnum.INCIDENT_SEVERITY, parameters);
    getParameters(tree.getEsgTreeDto().getIncidentType(), ParameterTypeEnum.INCIDENT_TYPE, parameters);
    for (ActionPlanCategoryParameterDto element : tree.getEsgTreeDto().getActionPlanCategory()) {
      element.setType(ParameterTypeEnum.ACTION_PLAN_CATEGORY);
      ActionPlanCategoryParameter actionPlanCategory = parameterMapper.actionPlanCategoryParameterDtoToActionPlanCategoryParameter(
          element);
      actionPlanCategoryParameters.add(actionPlanCategory);
    }
    getParameters(tree.getEsgTreeDto().getResponsible(), ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE, parameters);
    getParameters(tree.getEsgTreeDto().getQuarterProgress(), ParameterTypeEnum.ACTION_PLAN_QUARTER_PROGRESS, parameters);
    getParameters(tree.getEsgTreeDto().getSiteCategory(), ParameterTypeEnum.ESG_SITE_CATEGORY, parameters);
    getParameters(tree.getEsgTreeDto().getPercentRealization(), ParameterTypeEnum.PERCENT_REALIZATION, parameters);
    getParameters(tree.getEsgTreeDto().getSeverityESGAp(), ParameterTypeEnum.SEVERITY_ESG_AP, parameters);
    getParameters(tree.getEsgTreeDto().getRiskLevels(), ParameterTypeEnum.RISK_LEVEL, parameters);
    getParameters(tree.getEsgTreeDto().getESGStandardPerformance(), ParameterTypeEnum.ESG_STANDERD_PERFORMANCE, parameters);
    if (tree.getEsgTreeDto().getAccidentIndicator() != null) {
      for (ParameterDto element : tree.getEsgTreeDto().getAccidentIndicator()) {
        element.setActive(true);
        accidentIndicatorRepository.save(impactDataMapper.parameterDtoToAccidentIndicator(element));
      }
    }
    getParameters(tree.getEsgTreeDto().getScoring(), ParameterTypeEnum.ESG_SCORING, parameters);
    getParameters(tree.getEsgTreeDto().getGrade(), ParameterTypeEnum.ESG_GRADE, parameters);
    getParameters(tree.getEsgTreeDto().getActionPlanStatus(), ParameterTypeEnum.ACTION_PLAN_STATUS, parameters);
  }

  public void saveFundTreeDto(FundTreeDto fundTreeDto, List<Parameter> parameters) {
    getParameters(fundTreeDto.getEmploymentRatio(), ParameterTypeEnum.EMPLOYMENT_RATIO, parameters);
    getParameters(fundTreeDto.getTaxRatio(), ParameterTypeEnum.TAX_RATIO, parameters);
    getParameters(fundTreeDto.getOffCatalogMaxEmploymentRatio(), ParameterTypeEnum.OFF_CATALOG_MAX_EMPLOYMENT_RATIO, parameters);
    getParameters(fundTreeDto.getFreeMaxEmploymentRatio(), ParameterTypeEnum.FREE_MAX_EMPLOYMENT_RATIO, parameters);
    getParameters(fundTreeDto.getOcaMaxEmploymentRatio(), ParameterTypeEnum.OCA_MAX_EMPLOYMENT_RATIO, parameters);
    getParameters(fundTreeDto.getOcaCatalogMaxEmploymentRatio(), ParameterTypeEnum.OCA_CATALOG_MAX_EMPLOYMENT_RATIO, parameters);
    getParameters(fundTreeDto.getFundType(), ParameterTypeEnum.FUND_TYPE, parameters);
    getParameters(fundTreeDto.getClosingType(), ParameterTypeEnum.CLOSING_TYPE, parameters);
    getParameters(fundTreeDto.getFundRaisingStatus(), ParameterTypeEnum.FUND_RAISING_STATUS, parameters);
    getParameters(fundTreeDto.getLegalForm(), ParameterTypeEnum.LEGAL_FORM, parameters);
    getParameters(fundTreeDto.getValuationMethod(), ParameterTypeEnum.VALUATION_METHOD, parameters);
    getParameters(fundTreeDto.getEventType(), ParameterTypeEnum.EVENT_TYPE, parameters);
    getParameters(fundTreeDto.getFundMeetingType(), ParameterTypeEnum.FUND_MEETING_TYPE, parameters);
  }

  public void saveStatusTreeDto(StatusTreeDto statusTreeDto, List<Parameter> parameters) {
    getParameters(statusTreeDto.getCompanyStatus(), ParameterTypeEnum.COMPANY_STATUS, parameters);
    getParameters(statusTreeDto.getContactStatus(), ParameterTypeEnum.CONTACT_STATUS, parameters);
    getParameters(statusTreeDto.getDealStatus(), ParameterTypeEnum.DEAL_STATUS, parameters);
    getParameters(statusTreeDto.getFundStatus(), ParameterTypeEnum.FUND_STATUS, parameters);
    fundStatusParameterRepository.saveAll(statusTreeDto.getFundStatusParameters().stream()
        .map(parameterMapper::fundStatusParameterDtoToFundStatusParameter).collect(
            Collectors.toList()));
    getParameters(statusTreeDto.getInvestorStatus(), ParameterTypeEnum.INVESTOR_STATUS, parameters);
  }

  public void saveInvestorTreeDto(InvestorTreeDto investorTreeDto, List<Parameter> parameters) {
    if (investorTreeDto.getInvestorCashflowType() != null) {
      for (InvestorCashflowTypeDto element : investorTreeDto.getInvestorCashflowType()) {
        investorCashflowTypeService.saveInvestorCashflowType(element);
      }
    }
    getParameters(investorTreeDto.getInvestorCategory(), ParameterTypeEnum.INVESTOR_CATEGORY, parameters);
    getParameters(investorTreeDto.getVehicleType(), ParameterTypeEnum.VEHICLE_TYPE, parameters);
    getParameters(investorTreeDto.getKycRisk(), ParameterTypeEnum.KYC_RISK, parameters);
  }

  public void saveCashflowTreeDto(CashflowTreeDto cashflowTreeDto, List<Parameter> parameters) {
    if (cashflowTreeDto.getInvestementCashflowType() != null) {
      for (InvestementCashflowTypeDto element : cashflowTreeDto
          .getInvestementCashflowType()) {
        investementCashflowTypeService.saveInvestementCashflowType(element);
      }
    }
    if (cashflowTreeDto.getCashflowFields() != null) {
      List<CashflowFields> cashflowFormulaFields = new ArrayList<>();
      for (CashflowFieldsDto element : cashflowTreeDto
          .getCashflowFields()) {

        element.setDependents(new ArrayList<>());
          CashflowFields saved  =cashflowFieldsRepository.save(cashflowConfigurationParametersMapper.cashflowFieldsDtoToCashflowFields(element));

          if (saved.getFormula() != null && !saved.getFormula().isEmpty()) {
              cashflowFormulaFields.add(saved);

          }
      }
      for (CashflowFields element : cashflowFormulaFields) {
        cashflowFieldsService.saveCashflowFormulaField(element);
      }
    }
    getParameters(cashflowTreeDto.getCashflowStage(), ParameterTypeEnum.CASHFLOW_STAGE, parameters);
    getParameters( cashflowTreeDto.getInvestmentRate(), ParameterTypeEnum.INVESTMENT_RATE, parameters);
    if (cashflowTreeDto.getOptionsCashflow() != null) {
      getParameters(cashflowTreeDto.getOptionsCashflow(), ParameterTypeEnum.OPTIONS_CASHFLOW, parameters);
    }
  }

  public void savePositionTreeDto(PositionTreeDto positionTreeDto, List<Parameter> parameters) {
    if (positionTreeDto.getPositionFields() != null) {
      List<PositionFields> positionFields = positionTreeDto.getPositionFields().stream().
          map(positionFieldsMapper::positionFieldsDtoToPositionFields)
          .toList();
      positionFieldsRepository.saveAll(positionFields);
    }

  }

  public void saveCurrencyTreeDto(CurrencyTreeDto currencyTreeDto) {
    if (currencyTreeDto.getCurrencies() != null) {
      if (!currencyTreeDto.getCurrencies().isEmpty()) {
        List<Currency> currencies = new ArrayList<>();
        currencies.addAll(currencyTreeDto.getCurrencies().stream()
            .map(currencyMapper::currencyDtoToCurrency)
            .collect(Collectors.toList()));
        currencyRepo.saveAll(currencies);
      }
    }
    if (currencyTreeDto.getCurrencyConfig() != null) {
      if (currencyTreeDto.getCurrencyConfig().getDefaultCurrency() != null) {
        currencyRepo.save(
            currencyMapper.currencyDtoToCurrency(
                currencyTreeDto.getCurrencyConfig().getDefaultCurrency()));
        currencyRepo.updateDefaultCurrency(
            currencyTreeDto.getCurrencyConfig().getDefaultCurrency().getId());
      }
      if (currencyTreeDto.getCurrencyConfig().getReferenceCurrency() != null) {
        currencyRepo.save(
            currencyMapper.currencyDtoToCurrency(
                currencyTreeDto.getCurrencyConfig().getReferenceCurrency()));
        currencyRepo.updateReferenceCurrency(
            currencyTreeDto.getCurrencyConfig().getReferenceCurrency().getId());
      }
    }
    if (currencyTreeDto.getForex() != null) {
      for (ForexDto element : currencyTreeDto.getForex()) {
        forexService.saveForex(element);
      }
    }

  }

  public void saveCompanyTreeDto(CompanyTreeDto companyTreeDto, List<Parameter> parameters,
      List<CommitteeDecisionParameter> committeeDecisionParameters) {
    for (MeetingCategoryDto element : companyTreeDto.getMeetingType()) {
      meetingCategoryService.saveCategory(element);
    }
    if (companyTreeDto.getFinancialType() != null) {
      for (FinancialTypeDto element : companyTreeDto.getFinancialType()) {
        financialTypeService.saveFinancialType(element);
      }
    }
    if (companyTreeDto.getSectors() != null) {
      List<Sector> sectorsToBeDeleted = sectorRepo.findByActiveTrueOrderBySortRankAsc().stream()
          .filter(sectorDto -> !companyTreeDto.getSectors().stream().map(SectorDto::getId)
              .toList().contains(sectorDto.getId())).toList();
      sectorsToBeDeleted.forEach(sector -> sector.setActive(false));
      sectorRepo.saveAll(sectorsToBeDeleted);
      for (SectorDto element : companyTreeDto.getSectors()) {
        sectorService.saveSector(element);
      }
    }
    getParameters(companyTreeDto.getAlertType(), ParameterTypeEnum.ALERT_TYPE, parameters);
    getParameters(companyTreeDto.getBusinessModelType(), ParameterTypeEnum.BUSINESS_MODEL_TYPE, parameters);
    getParameters(companyTreeDto.getCompanyLegalForm(), ParameterTypeEnum.COMPANY_LEGAL_FORM, parameters);
    getParameters(companyTreeDto.getExitType(), ParameterTypeEnum.EXIT_TYPE, parameters);
    getParameters(companyTreeDto.getFinancialStatus(), ParameterTypeEnum.FINANCIAL_STATUS, parameters);
    getParameters(companyTreeDto.getFinancialSector(), ParameterTypeEnum.FINANCIAL_SECTOR, parameters);
    getParameters(companyTreeDto.getShareholdingType(), ParameterTypeEnum.SHAREHOLDING_TYPE, parameters);
    getParameters(companyTreeDto.getMainReason(), ParameterTypeEnum.MAIN_REASON, parameters);
    getParameters(companyTreeDto.getCommitteeStatus(), ParameterTypeEnum.COMMITTEE_STATUS, parameters);
    getParameters(companyTreeDto.getStatusReceivablePayment(), ParameterTypeEnum.STATUS_RECEIVABLE_PAYMENT, parameters);
    getParameters(companyTreeDto.getStatusReceivableValidation(), ParameterTypeEnum.STATUS_RECEIVABLE_VALIDATION, parameters);
    getParameters(companyTreeDto.getMonitoringCategory(), ParameterTypeEnum.MONITORING_CATEGORY, parameters);
    getParameters(companyTreeDto.getReceivableType().stream().map(ReceivableTypeParamDto::getType).toList(),
        ParameterTypeEnum.RECEIVABLE_TYPE, parameters);
    getParameters(companyTreeDto.getPayableType().stream().map(ReceivableTypeParamDto::getType).toList(), ParameterTypeEnum.PAYABLE_TYPE,
        parameters);
    for (CommitteeDecisionParameterDto element : companyTreeDto.getCommitteeDecision()) {
      CommitteeDecisionParameter param = committeeMapper.committeeDecisionParameterDtoToCommitteeDecisionParameter(
          element);
      param.setType(ParameterTypeEnum.COMMITTEE_DECISION);
      committeeDecisionParameters.add(param);
    }
    getParameters(companyTreeDto.getDealCompanyType(), ParameterTypeEnum.DEAL_COMPANY_TYPE, parameters);
    manageReceivableMatchingByType(companyTreeDto.getReceivableType(),
        ParameterTypeEnum.RECEIVABLE_TYPE);
    manageReceivableMatchingByType(companyTreeDto.getPayableType(),
        ParameterTypeEnum.PAYABLE_TYPE);
  }

  @Transactional
  public void manageReceivableMatchingByType(List<ReceivableTypeParamDto> elements,
      ParameterTypeEnum receivableType) {
    List<ReceivableAndInvestmentCashflowTypeMatching> receivableMatchingConfigs = new ArrayList<>();
    for (ReceivableTypeParamDto element : elements) {
      InvestementCashflowType cashflowType = this.findCorrespondentCashflowType(element);
      InvestorCashflowType investorCashflowType = this.findCorrespondantInvestorCashflowType(element);
      if (cashflowType != null && investorCashflowType != null) {
        receivableMatchingConfigs.add(
            this.updateExistingMatchingConfigWithNewInvestorAndNewInvestmentCashFlowType(element, receivableType, investorCashflowType,
                cashflowType));
      } else if (cashflowType != null || investorCashflowType != null) {
        if (cashflowType != null) {
          receivableMatchingConfigs.add(
              this.updateExistingMatchingConfigWithNewInvestmentCashFlowType(element, receivableType, cashflowType));
        } else {
          receivableMatchingConfigs.add(
              this.updateExistingMatchingConfigWithNewInvestorCashFlowType(element, receivableType, investorCashflowType));
        }
      } else {
        this.deleteMatchingConfig(receivableType, element);
      }
    }
    receivableAndInvestmentCashflowTypeMatchingRepository.saveAll(receivableMatchingConfigs);
  }

  private void deleteMatchingConfig(ParameterTypeEnum receivableType, ReceivableTypeParamDto element) {
    if (element.getType().getId() != null) {
      Parameter param = parameterRepository.findById(element.getType().getId()).orElse(null);
      ReceivableAndInvestmentCashflowTypeMatching matchingConfig = this.findRelatedMatchingIfExist(receivableType, param);
      if (matchingConfig != null) {
        receivableAndInvestmentCashflowTypeMatchingRepository.deleteById(
            matchingConfig.getId());
      }
    }
  }

  private ReceivableAndInvestmentCashflowTypeMatching updateExistingMatchingConfigWithNewInvestorCashFlowType(
      ReceivableTypeParamDto element, ParameterTypeEnum receivableType, InvestorCashflowType investorCashflowType) {
    ReceivableAndInvestmentCashflowTypeMatching matchingConfig;
    if (element.getType().getId() != null) {
      Parameter param = parameterRepository.findById(element.getType().getId()).orElse(null);
      matchingConfig = this.findRelatedMatchingIfExist(receivableType, param);
      if (matchingConfig != null) {
        this.updateMatchingConfig(matchingConfig, receivableType, null, investorCashflowType);
      } else {
        matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
        this.updateMatchingConfig(matchingConfig, receivableType, null, investorCashflowType, param);
      }
    } else {
      matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
      Parameter param = parameterRepository.findParameterByValueAndTypeAndActiveTrue(element.getType().getValue(), receivableType).get(0);
      this.updateMatchingConfig(matchingConfig, receivableType, null, investorCashflowType, param);
    }
    return matchingConfig;
  }

  private ReceivableAndInvestmentCashflowTypeMatching updateExistingMatchingConfigWithNewInvestorAndNewInvestmentCashFlowType(
      ReceivableTypeParamDto element, ParameterTypeEnum receivableType, InvestorCashflowType investorCashflowType,
      InvestementCashflowType cashflowType) {
    ReceivableAndInvestmentCashflowTypeMatching matchingConfig;
    if (element.getType().getId() != null) {
      Parameter param = parameterRepository.findById(element.getType().getId()).orElse(null);
      matchingConfig = this.findRelatedMatchingIfExist(receivableType, param);
      if (matchingConfig != null) {
        this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, investorCashflowType);
      } else {
        matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
        this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, investorCashflowType, param);
      }
    } else {
      matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
      Parameter param = parameterRepository.findParameterByValueAndTypeAndActiveTrue(element.getType().getValue(), receivableType).get(0);
      this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, investorCashflowType, param);
    }
    return matchingConfig;
  }


  private InvestementCashflowType findCorrespondentCashflowType(ReceivableTypeParamDto element) {
    if (this.isInvestmentCashflowNotNull(element)) {
      return (element.getCorrespondantCashflowType().getId() != null)
          ? investementCashflowTypeRepo.findById(
          element.getCorrespondantCashflowType().getId()).orElse(null)
          : investementCashflowTypeRepo
              .findByCode(element.getCorrespondantCashflowType().getCode()).get(0);
    }
    return null;
  }

  private InvestorCashflowType findCorrespondantInvestorCashflowType(ReceivableTypeParamDto element) {
    if (this.isInvestorCashflowNotNull(element)) {
      return (element.getCorrespondantInvestorCashflowType().getId() != null)
          ? investorCashflowTypeRepo.findById(
          element.getCorrespondantInvestorCashflowType().getId()).orElse(null)
          : investorCashflowTypeRepo
              .findByCode(element.getCorrespondantInvestorCashflowType().getCode()).get(0);
    }
    return null;
  }

  public void saveDealStructureTreeDto(DealStructureTreeDto dealStructureTreeDto, List<Parameter> parameters) {
    if (dealStructureTreeDto.getCompanyProfileParams() != null) {
      List<OtherParameter> companyprofile = new ArrayList<>();
      for (OtherParameterDto element : dealStructureTreeDto.getCompanyProfileParams()) {
        OtherParameter param = parameterMapper.otherParameterDtoToOtherParameter(element);
        param.setSection(ParameterSectionEnum.COMPANY_PROFILE);
        companyprofile.add(param);
      }
      otherParameterRepository.saveAll(companyprofile);
    }

    if (dealStructureTreeDto.getDealInfoParams() != null) {
      List<OtherParameter> dealInfoParams = new ArrayList<>();
      for (OtherParameterDto element : dealStructureTreeDto.getDealInfoParams()) {
        OtherParameter param = parameterMapper.otherParameterDtoToOtherParameter(element);
        param.setSection(ParameterSectionEnum.DEAL_INFO);
        dealInfoParams.add(param);
      }
      otherParameterRepository.saveAll(dealInfoParams);
    }
    getParameters(dealStructureTreeDto.getIcApproval(), ParameterTypeEnum.IC_APPROVAL, parameters);

    getParameters(dealStructureTreeDto.getKeyFigures(), ParameterTypeEnum.KEY_FIGURES, parameters);
    getParameters(dealStructureTreeDto.getValuationAtEntry(), ParameterTypeEnum.VALUATION_AT_ENTRY, parameters);
    getParameters(dealStructureTreeDto.getCashInCashOut(), ParameterTypeEnum.CASH_IN_OUT, parameters);
  }

  public void saveGeneralParametersDto(GeneralParametersDto generalParametersDto, List<Parameter> parameters) {
    if (generalParametersDto.getRegions() != null) {
      for (RegionDto element : generalParametersDto.getRegions()) {
        regionService.saveRegion(element);
      }
    }
    if (generalParametersDto.getActivityTypes() != null) {
      List<Parameter> parameterList = new ArrayList<>();
      for (ParameterDto parameterDto : generalParametersDto.getActivityTypes()) {
        Parameter parameter = parameterMapper.parameterDtoToParameter(parameterDto);
        parameterList.add(parameter);
      }
      parameterRepository.saveAll(parameterList);
    }
    if (generalParametersDto.getOffices() != null) {
      for (OfficeDto element : generalParametersDto.getOffices()) {
        officeService.saveOffice(element);
      }
    }
    getParameters(generalParametersDto.getActivityTypes(), ParameterTypeEnum.ACTIVITY_TYPE, parameters);
  }

  private ReceivableAndInvestmentCashflowTypeMatching updateExistingMatchingConfigWithNewInvestmentCashFlowType(
      ReceivableTypeParamDto element, ParameterTypeEnum receivableType, InvestementCashflowType cashflowType) {
    ReceivableAndInvestmentCashflowTypeMatching matchingConfig;
    if (element.getType().getId() != null) {
      Parameter param = parameterRepository.findById(element.getType().getId()).orElse(null);
      matchingConfig = this.findRelatedMatchingIfExist(receivableType, param);
      if (matchingConfig != null) {
        this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, null);
      } else {
        matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
        this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, null, param);
      }
    } else {
      matchingConfig = new ReceivableAndInvestmentCashflowTypeMatching();
      Parameter param = parameterRepository.findParameterByValueAndTypeAndActiveTrue(element.getType().getValue(), receivableType).get(0);
      this.updateMatchingConfig(matchingConfig, receivableType, cashflowType, null, param);
    }
    return matchingConfig;
  }

  private void updateMatchingConfig(ReceivableAndInvestmentCashflowTypeMatching matchingConfig, ParameterTypeEnum receivableType,
      InvestementCashflowType investementCashflowType, InvestorCashflowType investorCashflowType, Parameter... param) {
    matchingConfig.setCorrespondantInvestmentCashflow(investementCashflowType);
    matchingConfig.setCorrespondantInvestorCashflow(investorCashflowType);
    matchingConfig.setPayable(receivableType.equals(ParameterTypeEnum.PAYABLE_TYPE));
    if (Arrays.stream(param).count() == 1) {
      matchingConfig.setType(Arrays.stream(param).findFirst().get());
    }
  }

  private boolean isInvestmentCashflowNotNull(ReceivableTypeParamDto element) {
    return element.getCorrespondantCashflowType() != null && (
        element.getCorrespondantCashflowType().getId() != null
            || element.getCorrespondantCashflowType().getCode() != null);
  }

  private boolean isInvestorCashflowNotNull(ReceivableTypeParamDto element) {
    return element.getCorrespondantInvestorCashflowType() != null && (
        element.getCorrespondantInvestorCashflowType().getId() != null
            || element.getCorrespondantInvestorCashflowType().getCode() != null);
  }

  private ReceivableAndInvestmentCashflowTypeMatching findRelatedMatchingIfExist(ParameterTypeEnum receivableType, Parameter param) {
    return (receivableType
        .equals(ParameterTypeEnum.PAYABLE_TYPE))
        ? receivableAndInvestmentCashflowTypeMatchingRepository
        .findByTypeAndPayableTrue(param)
        : receivableAndInvestmentCashflowTypeMatchingRepository
            .findByTypeAndPayableFalse(param);
  }


}
