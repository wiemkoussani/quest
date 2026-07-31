package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.agentic.model.investor.OptionModelDTO;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.receivable.ReceivableAndInvestmentCashflowTypeMatching;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.dto.receivable.ReceivableTypeParamDto;
import com.africinvest.erp.dto.team.TeamGroupDto;
import com.africinvest.erp.dto.team.TeamMemberDto;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.erp.repository.esg.ActionPlanCategoryParameterRepository;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.receivable.ReceivableAndInvestmentCashflowTypeMatchingRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Parameter.IFinancialTypeSevice;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Workflow.IWorkflowService;

import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ParameterServiceImpl implements IParameterService {

  final AccidentIndicatorRepository accidentIndicatorRepository;

  private final ParameterRepository parameterRepository;

  private final DefaultParameterConfigurationRepository defaultParameterConfigurationRepository;

  private final IFinancialTypeSevice financialTypeService;

  private final RegionRepository regionRepo;

  private final SectorRepository sectorRepo;

  private final CurrencyRepository currencyRepo;

  private final InvestementCashflowTypeRepository investementCashflowTypeRepo;

  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;

  private final ParameterMapper parameterMapper;

  private final OrderedParameterRepository orderedParameterRepository;


  private final InvestmentTypeParameterRepository investmentTypeParameterRepository;

  private final ActionPlanCategoryParameterRepository actionPlanCategoryParameterRepository;

  private final IWorkflowService workflowService;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final OverviewFieldsRepository overviewFieldsRepository;

  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository;

  private final StatusRepository statusRepository;
  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final SynonymParameterRespository synonymParameterRespository;

  private final ReceivableAndInvestmentCashflowTypeMatchingRepository receivableAndInvestmentCashflowTypeMatchingRepository;

  private final FieldsConfigurationRepository fieldsConfigurationRepository;

  private final OverviewConfigurationMapper overviewConfigurationMapper;

  private final CurrencyMapper currencyMapper;
  private final FieldsConfigurationMapper fieldsConfigurationMapper;
  private final SectorMapper sectorMapper;
  private final RegionMapper regionMapper;

  private final InvestorMapper mapper ;

  private final BidirectionalRelationParameterRepository bidirectionalRelationParameterRepository;
  private final InvestorCashflowTypeMapper investorCashflowTypeMapper;
  private final SubsidiaryParametersRepository subsidiaryParametersRepository;

  @Override
  public List<OrderedParameterDto> getOrderedCollectionByType(ParameterTypeEnum paramType) {
    List<OrderedParameter> paramList = orderedParameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(paramType);
    return paramList.stream().map(parameterMapper::orderedParameterToOrderedParameterDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<InvestmentTypeDto> getInvestmentTypes() {
    List<InvestmentTypeDto> result = new ArrayList<>();
    investmentTypeParameterRepository.findByActiveTrueOrderBySortRankAsc().forEach(element -> {
      InvestmentTypeDto dto = parameterMapper.investmentTypeParameterToInvestmentTypeDto(element);
      result.add(dto);
    });
    return result;
  }

  // ParameterServiceImpl
  @Override
  public List<OptionModelDTO> getParametersByType(ParameterTypeEnum type) {
    return parameterRepository
            .findByTypeAndActiveTrueOrderBySortRankAsc(type)
            .stream()
            .map(mapper::parameterToOptionModelDto)
            .collect(Collectors.toList());
  }

  @Override
  public List<String> getInvestorParameters(ParameterTypeEnum type) {
    return parameterRepository
            .findByTypeAndActiveTrueOrderBySortRankAsc(type)
            .stream()
            .map(p -> p.getValue())
            .filter(v -> v != null && !v.isBlank())
            .toList();
  }



  @Override
  public List<ActionPlanCategoryParameterDto> getActionPlanCategories() {
    List<ActionPlanCategoryParameterDto> result = new ArrayList<>();
    actionPlanCategoryParameterRepository
        .findByActiveTrueOrderBySortRankAsc()
        .forEach(element -> {
          ActionPlanCategoryParameterDto dto = parameterMapper.actionPlanCategoryParameterToActionPlanCategoryParameterDto(
              element);
          result.add(dto);
        });
    return result;
  }

  @Override
  public ParameterDto getMaximumHoursWorkingperDay() {
    List<Parameter> params = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(
            ParameterTypeEnum.TIMESHEET_MAX_HOURS_WORKING_PER_DAY);
    Iterator<Parameter> iterator = params.iterator();
    Parameter param;
    List<ParameterDto> paramsDto = new ArrayList<>();
    while (iterator.hasNext()) {
      param = iterator.next();
      paramsDto.add(parameterMapper.parameterToParameterDto(param));
    }
    return paramsDto.get(0);
  }


  @Override
  public List<FinancialTypeDto> getFinancialType() {
    return financialTypeService.getAllFinancialTypes();
  }

  @Override
  public List<SynonymParameterDto> getCompletionIndicator() {
    List<SynonymParameter> list = synonymParameterRespository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.COMPLETION_INDICATOR);
    Iterator<SynonymParameter> iterator = list.iterator();
    SynonymParameter param;
    List<SynonymParameterDto> listDto = new ArrayList<>();
    while (iterator.hasNext()) {
      param = iterator.next();
      listDto.add(
          parameterMapper.synonymParameterToSynonymParameterDto(param));
    }
    return listDto;
  }

  public void loadInvestorCategoryParameters(
          Map<String, ParameterDto> valueToParam,
          List<String> allCategoryValues) {

    parameterRepository
            .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.INVESTOR_CATEGORY)
            .forEach(p -> {
              valueToParam.put(p.getValue(), new ParameterDto(p.getId(), p.getValue()));
              allCategoryValues.add(p.getValue());
            });
  }

  @Override
  @Transactional
  public List<RegionDto> getRegions() {
    List<RegionDto> regionsDto = new ArrayList<>();
    List<Region> regions = regionRepo.findByActiveTrueOrderBySortRankAsc();
    Iterator<Region> iterator = regions.iterator();
    Region region;
    while (iterator.hasNext()) {
      region = iterator.next();
      regionsDto.add(regionMapper.regionToRegionDto(region));
    }

    return regionsDto;

  }

  @Override
  @Transactional
  public List<SectorDto> getSectors() {
    List<SectorDto> sectorsDto = new ArrayList<>();
    List<Sector> sectors = sectorRepo.findByActiveTrueOrderBySortRankAsc();
    Iterator<Sector> iterator = sectors.iterator();
    Sector sector;
    while (iterator.hasNext()) {
      sector = iterator.next();
      sectorsDto.add(sectorMapper.sectorToSectorDto(sector));
    }

    return sectorsDto;

  }

  @Override
  public List<CurrencyDto> getCurrencies() {
    List<CurrencyDto> CurrenciesDto = new ArrayList<>();
    List<Currency> currencies = currencyRepo.findByActiveTrueOrderBySortRankAsc();
    for (Currency currency : currencies) {
      CurrenciesDto.add(currencyMapper.currencyToCurrencyDto(currency));
    }
    return CurrenciesDto;
  }


  @Override
  public List<InvestementCashflowTypeDto> getInvestementCashflowType(String type) {
    List<InvestementCashflowTypeDto> investementCashflowTypeDto = new ArrayList<>();
    List<InvestementCashflowType> investementCashflowType;
    if (type.equalsIgnoreCase("valuation")) {
      investementCashflowType = investementCashflowTypeRepo
          .findByTypeAndActiveTrueOrderBySortRankAsc(CashflowTypeEnum.VALUATION);
    } else {
      investementCashflowType = investementCashflowTypeRepo
          .findByTypeNotAndActiveTrueOrderBySortRankAsc(CashflowTypeEnum.VALUATION);
    }
    for (InvestementCashflowType investement : investementCashflowType) {
      investementCashflowTypeDto.add(
          investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
              investement));
    }
    return investementCashflowTypeDto;
  }


  @Override
  public List<PipelineStatusGroupedByWorkflowDto> getAllUsedPipelineStatusGroupByWorkflowDefinition() {
    List<PipelineStatusGroupedByWorkflowDto> result = new ArrayList<>();
    List<WorkflowDefinitionDto> usedWorkflowDefinitionList = workflowService.getAllUsedWorkflowDefinition();
    for (WorkflowDefinitionDto workflowDefinitionDto : usedWorkflowDefinitionList) {
      List<StatusDto> pipelineStatuses = workflowDefinitionDto.getStatusGroup().getStatus().stream()
          .filter(status -> status.getRelatedConcreteStatus() != null && status.getRelatedConcreteStatus().equals(DealStatusEnum.PIPELINE))
          .collect(
              Collectors.toList());
      PipelineStatusGroupedByWorkflowDto pipelineStatusGroupedByWorkflowDto = new PipelineStatusGroupedByWorkflowDto(
          workflowDefinitionDto.getId(), workflowDefinitionDto.getVersion(),
          pipelineStatuses);
      result.add(pipelineStatusGroupedByWorkflowDto);
    }
    return result;
  }

  @Override
  public List<RoleTitleByUsedWorkflowDto> getAllUsedRoleTitles() {
    List<RoleTitleByUsedWorkflowDto> result = new ArrayList<>();
    List<WorkflowDefinitionDto> usedWorkflowDefinitionList = workflowService.getAllUsedWorkflowDefinition();
    for (WorkflowDefinitionDto workflowDefinitionDto : usedWorkflowDefinitionList) {
      List<TeamMemberDto> roleTitles = new ArrayList<>();
      for (TeamGroupDto teamGroupDto : workflowDefinitionDto.getCustomWorkflow().getTeamDefinition()
          .getTeamGroupList()) {
        roleTitles.addAll(teamGroupDto.getTeamMemberList());
      }
      result.add(new RoleTitleByUsedWorkflowDto(roleTitles, workflowDefinitionDto.getVersion()));
    }
    return result;
  }


  @Override
  public List<OverviewFieldsDto> getDealOverviewFieldsByWorkflowAndStatus(Long workflowDefinitionId,
      String statusLabel) {
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        workflowDefinitionId);
    List<OverviewFieldsDto> overviewFields = new ArrayList<>();
    Status status = workflowDefinition.getStatusGroup().getStatus().stream()
        .filter(elem -> elem.getLabel().equals(statusLabel)).findAny().orElse(null);
    if (status != null) {
      Long statusId = status.getId();
      for (OverviewFields overviewField : overviewFieldsRepository.findAllByRelatedEntityEnum(
          OverviewFieldRelatedEntityEnum.DEAL)) {
        List<OverviewFieldsStatusConfiguration> configByStatus = overviewField.getOverviewStatusConfigurations()
            .stream().filter(elem -> Objects.equals(elem.getStatus().getId(), statusId)).toList();
        overviewField.setOverviewStatusConfigurations(configByStatus);
        overviewFields.add(
            overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(overviewField));
      }
    }

    return overviewFields;
  }


  @Override
  public List<ReceivableTypeParamDto> getPayableType() {
    List<Parameter> list = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.PAYABLE_TYPE);
    Iterator<Parameter> iterator = list.iterator();
    Parameter param;
    List<ReceivableTypeParamDto> listDto = new ArrayList<>();
    while (iterator.hasNext()) {
      param = iterator.next();
      ReceivableTypeParamDto dto = new ReceivableTypeParamDto();
      ReceivableAndInvestmentCashflowTypeMatching matchingConfig = receivableAndInvestmentCashflowTypeMatchingRepository
          .findByTypeAndPayableTrue(param);
      dto.setType(parameterMapper.parameterToParameterDto(param));
      dto.setCorrespondantCashflowType(
          matchingConfig != null
              ? investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
              matchingConfig.getCorrespondantInvestmentCashflow())
              : null);
      dto.setCorrespondantInvestorCashflowType(
          matchingConfig != null
              ? investorCashflowTypeMapper.investorCashflowTypeToInvestorCashflowTypeDto(
              matchingConfig.getCorrespondantInvestorCashflow())
              : null);
      listDto.add(dto);
    }
    return listDto;
  }

  @Override
  public List<ReceivableTypeParamDto> getReceivableTypeParams() {
    List<Parameter> list = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.RECEIVABLE_TYPE);
    Iterator<Parameter> iterator = list.iterator();
    Parameter param;
    List<ReceivableTypeParamDto> listDto = new ArrayList<>();
    while (iterator.hasNext()) {
      param = iterator.next();
      ReceivableTypeParamDto dto = new ReceivableTypeParamDto();
      ReceivableAndInvestmentCashflowTypeMatching matchingConfig = receivableAndInvestmentCashflowTypeMatchingRepository
          .findByTypeAndPayableFalse(param);
      dto.setType(parameterMapper.parameterToParameterDto(param));
      dto.setCorrespondantCashflowType(
          matchingConfig != null
              ? investementCashflowTypeMapper.
              investementCashflowTypeToInvestementCashflowTypeDto(
                  matchingConfig.getCorrespondantInvestmentCashflow())
              : null);
      dto.setCorrespondantInvestorCashflowType(
          matchingConfig != null
              ? investorCashflowTypeMapper.investorCashflowTypeToInvestorCashflowTypeDto(
              matchingConfig.getCorrespondantInvestorCashflow())
              : null);
      listDto.add(dto);
    }
    return listDto;
  }

  @Override
  public ParameterDto getMaxHoursWorking() {
    List<Parameter> config = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(
            ParameterTypeEnum.TIMESHEET_MAX_HOURS_WORKING_PER_DAY);
    return parameterMapper.parameterToParameterDto(config.get(0));
  }

  @Override
  public List<DefaultParameterConfigurationDto> getDefaultParametersconfiguration() {
    List<DefaultParameterConfigurationDto> dtos = new ArrayList<>();
    List<DefaultParameterConfiguration> config = defaultParameterConfigurationRepository.findAll();
    dtos.addAll(
        config.stream().map(
                elt -> parameterMapper.defaultParameterConfigurationToDefaultParameterConfigurationDto(
                    elt))
            .collect(Collectors.toList()));
    return dtos;
  }

  @Override
  public CurrencyDto getDefaultCurrency() {
    Currency rst = currencyRepo.findByDefaultCurrencyTrueAndActiveTrue();
    if (rst != null) {
      return currencyMapper.currencyToCurrencyDto(rst);
    }
    return null;
  }

  @Override
  public FieldsConfigurationDto getFieldsConfigurationByKey(FieldsConfigurationEnum key) {
    FieldsConfiguration config = fieldsConfigurationRepository.findByFieldKey(key);
    return config != null ? fieldsConfigurationMapper.fieldsConfigurationToFieldsConfigurationDto(
        config) : null;
  }

  @Override
  public void deleteOverviewField(List<OverviewFields> overviewFields) {
    overviewFields.forEach(field -> {
      configurableOverviewFieldsRepository.deleteByField(field);
      overviewFieldsStatusConfigurationRepository.deleteByAssociatedField(field.getId());
    });
    overviewFieldsRepository.deleteAll(overviewFields);

  }

  @Override
  public void deleteRelatedOverviewFields(ConfigurableOverviewFieldsEnum configurableOverviewFieldsEnum, List<Long> ids) {
    List<ConfigurableOverviewFields> configurableFieldList = configurableOverviewFieldsRepository
        .findByTypeAndParameterIdIn(configurableOverviewFieldsEnum,
            ids);
    List<Long> overviewFieldsIdsToBeDeleted = configurableFieldList.stream()
        .map(configurableOverviewFields -> configurableOverviewFields.getField() != null ? configurableOverviewFields.getField().getId()
            : null)
        .filter(Objects::nonNull)
        .toList();
    overviewFieldsStatusConfigurationRepository.deleteByAssociatedFieldIdsList(overviewFieldsIdsToBeDeleted);
    configurableOverviewFieldsRepository.deleteByOverviewFieldIdIfExists(overviewFieldsIdsToBeDeleted);
    overviewFieldsRepository.deleteIfExists(overviewFieldsIdsToBeDeleted);
  }

  @Override
  public List<BidirectionalRelationParameterDto> getBidirectionalRelationParameters() {
    List<BidirectionalRelationParameterDto> result = new ArrayList<>();
    bidirectionalRelationParameterRepository
        .findByActiveTrueOrderBySortRankAsc()
        .forEach(element -> {
          BidirectionalRelationParameterDto dto = parameterMapper
              .bidirectionalRelationParameterToBidirectionalRelationParameterDto(element);
          result.add(dto);
        });
    return result;
  }

    @Override
    public List<SubsidiaryParmeterDto> getSubsidiaryParamaters() {
        List<SubsidiaryParmeterDto> result = new ArrayList<>();
        subsidiaryParametersRepository
                .findByActiveTrueOrderBySortRankAsc()
                .forEach(element -> {
                    SubsidiaryParmeterDto dto = parameterMapper
                            .subsidiaryParmeterToSubsidiaryParmeterDto(element);
                    result.add(dto);
                });
        return result;
    }


}
