package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ICApprovalMapper;
import com.africinvest.erp.converters.mappers.OverviewConfigurationMapper;
import com.africinvest.erp.converters.mappers.WorkflowDefinitionMapper;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.MandatoryFieldParametersDto;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.deal.IcApprovalDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationParametersDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OverviewFieldsParameterServiceImpl implements IOverviewFieldsParameterService {

  private final IWorkflowService workflowService;

  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final OverviewFieldsRepository overviewFieldsRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final OverviewConfigurationMapper overviewConfigurationMapper;

  private final ICompanyParameterService companyParameterService;

  private final ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;

  private final ICApprovalMapper icApprovalMapper;

  private final IParameterTypesService parameterTypesService;

  private final IcApprovalRepository icApprovalRepository;

  private final CustomFieldRepository customFieldRepository;


  @Override
  @Transactional
  public OverviewConfigurationParametersDto getOverviewConfigurationParameters()
      throws WorkflowDefinitionNotFoundException {
    OverviewConfigurationParametersDto dto = new OverviewConfigurationParametersDto();
    WorkflowDefinition retrievedWorkflowDefinition = workflowService.getLastUsedWorkflowDefinition();
    List<WorkflowDefinition> allUsedWorkflowDefinition =
        workflowDefinitionRepository.findByCustomWorkflowIdAndObsoleteIsFalse(
            retrievedWorkflowDefinition
                .getCustomWorkflow()
                .getId()
        );
    dto.setWorkflowDefinitionId(retrievedWorkflowDefinition.getId());
    dto.setAllWorkflowDefinitions(
        workflowDefinitionMapper.workflowDefinitionListToWorkflowDefinitionShortDtoList(
            allUsedWorkflowDefinition));
    dto.setSelectedWorkflow(
        workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
            retrievedWorkflowDefinition.getCustomWorkflow()));
    return dto;
  }

  @Override
  @Transactional
  public OverviewConfigurationParametersDto getOverviewConfigurationParametersByCustomWorkflowId(
      Long customWorkflowId)
      throws WorkflowDefinitionNotFoundException {
    OverviewConfigurationParametersDto dto = new OverviewConfigurationParametersDto();
    WorkflowDefinition retrievedWorkflowDefinition = workflowDefinitionRepository.findFirst1ByCustomWorkflowIdOrderByWorkflowModificationDateDesc(
        customWorkflowId);
    List<WorkflowDefinition> allUsedWorkflowDefinition =
        workflowDefinitionRepository.findByCustomWorkflowIdAndObsoleteIsFalse(
            retrievedWorkflowDefinition
                .getCustomWorkflow()
                .getId()
        );

    dto.setWorkflowDefinitionId(retrievedWorkflowDefinition.getId());
    if (!allUsedWorkflowDefinition.contains(retrievedWorkflowDefinition)) {
      allUsedWorkflowDefinition.add(retrievedWorkflowDefinition);
    }
    dto.setAllWorkflowDefinitions(
        workflowDefinitionMapper.workflowDefinitionListToWorkflowDefinitionShortDtoList(
            allUsedWorkflowDefinition));
    dto.setSelectedWorkflow(workflowDefinitionMapper.customWorkflowToCustomWorkflowDto(
        retrievedWorkflowDefinition.getCustomWorkflow()));
    return dto;
  }


  @Override
  public MandatoryFieldParametersDto getAllProcessOverviewFields(String lang) {
    MandatoryFieldParametersDto mandatoryFieldParametersDto = new MandatoryFieldParametersDto();
    List<ParameterDto> mainTermDtos = parameterTypesService.getCollectionByType(
        ParameterTypeEnum.MAIN_TERMS);
    List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos = companyParameterService.getCompanyKeyDate();
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypeDtos = getICApprovalInstrumentType();
    List<OverviewFields> overviewFields = overviewFieldsRepository.findAll();
    List<CustomField> customFields = customFieldRepository.findByRelatedOverviewField_IdIn(
        overviewFields.stream().map(OverviewFields::getId).toList()
    );

    Map<Long, String> translatedOverviewFields = customFields.stream()
        .collect(Collectors.toMap(
            customField -> customField.getRelatedOverviewField().getId(),
            customField -> lang.equals("en") ? customField.getFieldName() : customField.getFrenchFieldName()
        ));

    List<OverviewFieldsDto> staticFields = overviewFields.stream()
        .map(o -> {
          OverviewFieldsDto overviewFieldsDto = overviewConfigurationMapper.overviewFieldsToOverviewFieldsDtoIgnoreFieldConfigurationByStatus(
              o);
          overviewFieldsDto.setLabel(
              translatedOverviewFields.get(o.getId()) != null ? translatedOverviewFields.get(o.getId()) : overviewFieldsDto.getLabel());
          return overviewFieldsDto;
        })
        .collect(Collectors.toList());
    mandatoryFieldParametersDto.setOverviewFieldsDtos(staticFields);
    mandatoryFieldParametersDto.setMainTerms(mainTermDtos);
    mandatoryFieldParametersDto.setCompanyKeyDateParameterDtos(companyKeyDateParameterDtos);
    mandatoryFieldParametersDto.setIcApprovalInstrumentTypes(icApprovalInstrumentTypeDtos);
    return mandatoryFieldParametersDto;
  }

  @Override
  public MandatoryFieldParametersDto getAllOverviewFieldsByVisibility(Long destinationStatusId) {
    MandatoryFieldParametersDto mandatoryFieldParametersDto = new MandatoryFieldParametersDto();
    List<ParameterDto> mainTermDtos = parameterTypesService.getCollectionByType(
        ParameterTypeEnum.MAIN_TERMS);
    List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos = companyParameterService.getCompanyKeyDate();
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypeDtos = getICApprovalInstrumentType();
    List<OverviewFields> overviewFields = overviewFieldsRepository.findAll();
    List<OverviewFieldsDto> staticFields = getDisplayedOverviewFieldsDtos(destinationStatusId,
        overviewFields);
    mandatoryFieldParametersDto.setOverviewFieldsDtos(staticFields);

    List<ParameterDto> mainTerms = getDisplayedMaintermsForDestinationStatus(destinationStatusId, mainTermDtos, overviewFields);
    mandatoryFieldParametersDto.setMainTerms(mainTerms);

    List<CompanyKeyDateParameterDto> companyKeyDates = getDisplayedCompanyKeysDateForDestinationStatus(
        destinationStatusId, companyKeyDateParameterDtos, overviewFields);
    mandatoryFieldParametersDto.setCompanyKeyDateParameterDtos(companyKeyDates);

    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentType = getDisplayedIcApprovalInstrumentTypesForDestinationStatus(
        destinationStatusId, icApprovalInstrumentTypeDtos, overviewFields);
    mandatoryFieldParametersDto.setIcApprovalInstrumentTypes(icApprovalInstrumentType);
    return mandatoryFieldParametersDto;
  }

  public List<ICApprovalInstrumentTypeDto> getDisplayedIcApprovalInstrumentTypesForDestinationStatus(Long destinationStatusId,
      List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypeDtos, List<OverviewFields> overviewFields) {
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentType = new ArrayList<>();
    icApprovalInstrumentTypeDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        Optional<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfiguration = overviewFields1.get()
            .getOverviewStatusConfigurations().stream().filter(c ->
                c.getStatus().getId().equals(destinationStatusId) && c.getAssociatedField().getId()
                    .equals(overviewFields1.get().getId())).findFirst();
        if (overviewFieldsStatusConfiguration.isPresent()) {
          if (overviewFieldsStatusConfiguration.get().isDisplayed()) {
            icApprovalInstrumentType.add(m);
          }
        }
      }
    });
    return icApprovalInstrumentType;
  }

  public List<CompanyKeyDateParameterDto> getDisplayedCompanyKeysDateForDestinationStatus(Long destinationStatusId,
      List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos, List<OverviewFields> overviewFields) {
    List<CompanyKeyDateParameterDto> companyKeyDates = new ArrayList<>();
    companyKeyDateParameterDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        Optional<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfiguration = overviewFields1.get()
            .getOverviewStatusConfigurations().stream().filter(c ->
                c.getStatus().getId().equals(destinationStatusId) && c.getAssociatedField().getId()
                    .equals(overviewFields1.get().getId())).findFirst();
        if (overviewFieldsStatusConfiguration.isPresent()) {
          if (overviewFieldsStatusConfiguration.get().isDisplayed()) {
            companyKeyDates.add(m);
          }
        }
      }
    });
    return companyKeyDates;
  }

  public List<OverviewFieldsDto> getDisplayedOverviewFieldsDtos(Long destinationStatusId, List<OverviewFields> overviewFields) {
    List<OverviewFieldsDto> staticFields = new ArrayList<>();
    overviewFields.forEach(o -> {
      if (o.getMandatoryFieldsEnum() != null) {
        List<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurations = o.getOverviewStatusConfigurations()
            .stream().filter(c ->
                c.getStatus().getId().equals(destinationStatusId) && c.getAssociatedField().getId()
                    .equals(o.getId())).collect(Collectors.toList());
        if (!overviewFieldsStatusConfigurations.isEmpty()) {
          if (overviewFieldsStatusConfigurations.get(overviewFieldsStatusConfigurations.size() - 1)
              .isDisplayed()) {
            staticFields.add(overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(o));
          }
        }
      }
    });
    return staticFields;
  }

  public List<ParameterDto> getDisplayedMaintermsForDestinationStatus(Long destinationStatusId, List<ParameterDto> mainTermDtos,
      List<OverviewFields> overviewFields) {
    List<ParameterDto> mainTerms = new ArrayList<>();
    mainTermDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        Optional<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfiguration = overviewFields1.get()
            .getOverviewStatusConfigurations().stream().filter(c ->
                c.getStatus().getId().equals(destinationStatusId) && c.getAssociatedField().getId()
                    .equals(overviewFields1.get().getId())).findFirst();
        if (overviewFieldsStatusConfiguration.isPresent()) {
          if (overviewFieldsStatusConfiguration.get().isDisplayed()) {
            mainTerms.add(m);
          }
        }
      }
    });
    return mainTerms;
  }


  @Override
  public MandatoryFieldParametersDto getAllOverviewFieldsParameters() {
    MandatoryFieldParametersDto mandatoryFieldParametersDto = new MandatoryFieldParametersDto();
    List<ParameterDto> mainTermDtos = parameterTypesService.getCollectionByType(
        ParameterTypeEnum.MAIN_TERMS);
    List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos = companyParameterService.getCompanyKeyDate();
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypeDtos = getICApprovalInstrumentType();
    List<OverviewFieldsDto> staticFields = new ArrayList<>();
    List<OverviewFields> overviewFields = overviewFieldsRepository.findAll();
    overviewFields.forEach(o -> {
      if (o.getMandatoryFieldsEnum() != null && !o.getMandatoryFieldsEnum()
          .equals(MandatoryFieldsEnum.DEAL_DYNAMIC_MAIN_TERMS)
          && !o.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.COMPANY_DYNAMIC_KEY_DATES)
          && !o.getMandatoryFieldsEnum().equals(MandatoryFieldsEnum.DEAL_DYNAMIC_IC_APPROVAL)) {
        o.setOverviewStatusConfigurations(new ArrayList<>());
        staticFields.add(overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(o));
      }
    });
    mainTermDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get().setOverviewStatusConfigurations(new ArrayList<>());
        staticFields.add(
            overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(overviewFields1.get()));
      }
    });
    companyKeyDateParameterDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get().setOverviewStatusConfigurations(new ArrayList<>());
        staticFields.add(
            overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(overviewFields1.get()));
      }
    });
    icApprovalInstrumentTypeDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get().setOverviewStatusConfigurations(new ArrayList<>());
        staticFields.add(
            overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(overviewFields1.get()));
      }
    });
    mandatoryFieldParametersDto.setOverviewFieldsDtos(staticFields);
    return mandatoryFieldParametersDto;
  }


  @Override
  @Transactional
  public List<ICApprovalInstrumentTypeDto> getICApprovalInstrumentType() {
    List<ICApprovalInstrumentTypeDto> instrumentsTypesDto = new ArrayList<>();
    List<ICApprovalInstrumentType> instrumentTypes = icApprovalInstrumentTypeRepository
        .findByActiveTrueOrderBySortRankAsc();

    for (ICApprovalInstrumentType instrument : instrumentTypes) {
      instrumentsTypesDto.add(
          icApprovalMapper.icApprovalInstrumentTypeToICApprovalInstrumentTypeDto(instrument));
    }
    return instrumentsTypesDto;

  }

  @Override
  public List<IcApprovalDto> getIcApprovalDealRelatedParameters(Long dealId) {
    List<IcApprovalDto> icApprovalDtos = new ArrayList<>();
    List<IcApproval> icApprovals = icApprovalRepository.findAllByDealOpportunity(dealId);
    for (IcApproval icApproval : icApprovals) {
      IcApprovalDto icApprovalDto = new IcApprovalDto();
      icApprovalDto = icApprovalMapper.icApprovalToIcApprovalDto(icApproval);
      icApprovalDtos.add(icApprovalDto);
    }
    return icApprovalDtos;
  }

}
