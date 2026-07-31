package com.africinvest.erp.converters.mappers;


import static java.util.stream.Collectors.toList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.workflow.*;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.deal.ICApprovalInstrumentTypeRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.process.IProcessInstanceService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

@Mapper(config = GlobalMapperConfig.class, uses = {
    AfricinvestEntityMapper.class,
    WorkflowDefinitionMapper.class,
    AIUserMapper.class,
    DealSnapshotMapper.class,
    ICApprovalMapper.class,
    ParameterMapper.class,
    DealCompanyParametersMapper.class,
    DealCompanyMapper.class,
    GICSMapper.class,
    CompanyMapper.class,
    SPVMapper.class,
    CustomChecklistMapper.class,
    DealOverviewMapper.class,
    SubmittedFormMapper.class,
    FundDocumentMapper.class,
    DocumentMapper.class,
    CommonMapperService.class,
    AddressMapper.class,
    LocationMapper.class,
    CurrencyMapper.class,
    TaskFormFieldsMapper.class,
    InvestmentEntityMapper.class
})
public abstract class ProcessDefinitionMapper {


  @Autowired
  public ICApprovalInstrumentTypeRepository icApprovalInstrumentTypeRepository;
  @Autowired
  public OverviewFieldsRepository overviewRepository;
  @Autowired
  public AIUserMapper aiUserMapper;
  @Autowired
  public AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  public DocumentMapper documentMapper;
  @Lazy
  @Autowired
  public IProcessInstanceService processInstanceService;
  @Autowired
  public FormBuilderService formBuilderService;
  @Autowired
  public DealOverviewMapper dealOverviewMapper;
  @Autowired
  public CompanyMapper companyMapper;
  @Autowired
  public WorkflowDefinitionMapper workflowDefinitionMapper;
  @Autowired
  public SessionBean sessionBean;
  @Autowired
  public ParameterRepository parameterRepository;
  @Autowired
  public CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
  @Autowired
  public CustomChecklistMapper customChecklistMapper;
  @Autowired
  public ParameterMapper parameterMapper;
  @Autowired
  public DealCompanyParametersMapper dealCompanyParametersMapper;


  public abstract ProcessDefinition processDefinitionDtoToProcessDefinition(
      ProcessDefinitionDto processDefinitionDto);

  @AfterMapping
  public void setProcessDefinitionSteps(@MappingTarget ProcessDefinition processDefinition,
      ProcessDefinitionDto processDefinitionDto) {
    processDefinition.setSteps(this.processStepDtoListToProcessStepDefinitionList(
        processDefinitionDto.getProcessStepList(), processDefinition));
  }

  public abstract List<ProcessDefinition> processDefinitionDtoListToProcessDefinitionList(
      List<ProcessDefinitionDto> processDefinitionDtoList);

  public abstract List<ProcessStepDefinition> processStepDtoListToProcessStepDefinitionList(
      List<ProcessStepDto> ProcessStepDtoList, @Context ProcessDefinition processDefinition);

  @Mapping(target = "processMandatoryFieldsDefinition", ignore = true)
  @Mapping(target = "obsoleteSteps", ignore = true)
  @Mapping(target = "obsoleteArtifacts", ignore = true)
  @Mapping(target = "requiredValidation", source = "requiredValidations")
  @Mapping(target = "processDefinition", expression = "java( processDefinition )")
  public abstract ProcessStepDefinition processStepDtoToProcessStepDefinition(
      ProcessStepDto processStepDto, @Context ProcessDefinition processDefinition);

  @AfterMapping
  public void completeProcessStep(@MappingTarget ProcessStepDefinition processStepDefinition,
      ProcessStepDto processStepDto) {
    processStepDefinition.setProcessArtifactDefinitions(
        this.artifactDtoListToProcessArtifactList(processStepDto.getArtifacts(),
            processStepDefinition));
    processStepDefinition.setProcessMandatoryFieldsDefinition(
        this.processMandatoryFieldsDefinitionDtoToProcessMandatoryFieldsDefinition(
            processStepDto.getProcessMandatoryFieldsDefinition(), processStepDefinition));
    processStepDefinition.setProcessChecklistDefinition(
        this.processChecklistDefinitionDtoToProcessChecklistDefinition(
            processStepDto.getProcessChecklistDefinitionDto(), processStepDefinition));
  }

  @Mapping(target = "processStepDefinition", expression = "java( processStepDefinition )")
  public abstract ProcessChecklistDefinition processChecklistDefinitionDtoToProcessChecklistDefinition(
      ProcessChecklistDefinitionDto processChecklistDefinitionDto,
      @Context ProcessStepDefinition processStepDefinition);

  public abstract List<ProcessArtifactDefinition> artifactDtoListToProcessArtifactList(
      List<ArtifactDto> artifactDtoList, @Context ProcessStepDefinition processStepDefinition);

  @Mapping(target = "processStepDefinition", expression = "java( processStepDefinition )")
  public abstract ProcessArtifactDefinition artifactDtoToProcessArtifact(ArtifactDto artifactDto,
      @Context ProcessStepDefinition processStepDefinition);

  public abstract List<ProcessDefinitionDto> processDefinitionListToProcessDefinitionDtoList(
      List<ProcessDefinition> processDefinitionList);

  @Mapping(target = "previousVersions", ignore = true)
  @Mapping(target = "processStepList", source = "steps")
  public abstract ProcessDefinitionDto processDefinitionToProcessDefinitionDto(
      ProcessDefinition processDefinition);

  public abstract List<ProcessStepDto> processStepDefinitionListToProcessStepDtoList(
      List<ProcessStepDefinition> processStepDefinitionList);

  @Mapping(target = "requiredValidations", source = "requiredValidation")
  @Mapping(target = "artifacts", source = "processArtifactDefinitions")
  @Mapping(target = "obsoleteSteps", source = "obsoleteSteps", qualifiedByName = "setObsoleteSteps")
  @Mapping(target = "obsoleteArtifacts", source = "obsoleteArtifacts", qualifiedByName = "setObsoleteArtifacts")
  @Mapping(target = "nextStepsRanks", source = "nextStepDefinitions", qualifiedByName = "setNextStepsRanks")
  @Mapping(target = "processChecklistDefinitionDto", source = "processChecklistDefinition")
  public abstract ProcessStepDto processStepDefinitionToProcessStepDto(
      ProcessStepDefinition processStepDefinition);

  @Named("setObsoleteSteps")
  public List<ObsoleteStepDto> setObsoleteSteps(List<ProcessStepDefinition> obsoleteSteps) {
    List<ObsoleteStepDto> obsoleteStepDtoList = new ArrayList<>();
    if (obsoleteSteps != null) {
      for (ProcessStepDefinition obsoleteStep : obsoleteSteps) {
        obsoleteStepDtoList.add(new ObsoleteStepDto(obsoleteStep.getLabel()));
      }
    }
    return obsoleteStepDtoList;
  }

  @Named("setObsoleteArtifacts")
  public List<ObsoleteArtifactDto> setObsoleteArtifacts(
      List<ProcessArtifactDefinition> obsoleteArtifacts) {
    List<ObsoleteArtifactDto> obsoleteArtifactDtoList = new ArrayList<>();
    if (obsoleteArtifacts != null) {
      for (ProcessArtifactDefinition processArtifactDefinition : obsoleteArtifacts) {
        obsoleteArtifactDtoList.add(new ObsoleteArtifactDto(processArtifactDefinition.getLabel(),
            processArtifactDefinition.getProcessStepDefinition().getLabel()));
      }
    }
    return obsoleteArtifactDtoList;
  }

  @Named("setNextStepsRanks")
  public List<Integer> setNextStepsRanks(List<ProcessStepDefinition> nextStepDefinitions) {
    List<Integer> nextStepsRanks = new ArrayList<>();
    if (nextStepDefinitions != null) {
      for (ProcessStepDefinition nextStep : nextStepDefinitions) {
        nextStepsRanks.add(nextStep.getRank());
      }
    }
    return nextStepsRanks;
  }

  @Mapping(target = "processStepDefinition", ignore = true)
  public abstract ProcessChecklistDefinitionDto processChecklistDefinitionToProcessChecklistDefinitionDto(
      ProcessChecklistDefinition processChecklistDefinition);

  @Named(value = "processDefinitionDtoToProcessDefinition")
  public abstract List<ArtifactDto> processArtifactDefinitionListToProcessArtifactDtoList(
      List<ProcessArtifactDefinition> processArtifactDefinitionList);

  public abstract ArtifactDto processArtifactDefinitionToProcessArtifactDto(
      ProcessArtifactDefinition processArtifactDefinition);

  @Mapping(target = "dynamicICApprovalMandatoryFields", source = "dynamicICApprovalMandatoryFields", qualifiedByName = "getICApprovalInstrumentTypesFromIds")
  @Mapping(target = "dynamicSubICApprovalMandatoryFields", source = "dynamicSubICApprovalMandatoryFields", qualifiedByName = "getParametersFromIds")
  @Mapping(target = "dynamicCompanyKeyDatesMandatoryFields", source = "dynamicCompanyKeyDatesMandatoryFields", qualifiedByName = "getCompanyKeyDateParametersFromIds")
  @Mapping(target = "dynamicDealMainTermMandatoryFields", source = "dynamicDealMainTermMandatoryFields", qualifiedByName = "getParametersFromIds")
  @Mapping(target = "customKeyFigureFields", source = "customKeyFigureFields", qualifiedByName = "getOverviewFieldsFromIds")
  @Mapping(target = "customValuationAtEntryFields", source = "customValuationAtEntryFields", qualifiedByName = "getOverviewFieldsFromIds")
  @Mapping(target = "customOtherDealInfoFields", source = "customOtherDealInfoFields", qualifiedByName = "getOverviewFieldsFromIds")
  @Mapping(target = "customDealOverviewFields", source = "customDealOverviewFields", qualifiedByName = "getOverviewFieldsFromIds")
  @Mapping(target = "processStepDefinition", expression = "java( processStepDefinition )")
  public abstract ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinitionDtoToProcessMandatoryFieldsDefinition(
      ProcessMandatoryFieldsDefinitionDto processMandatoryFieldsDefinitionDto,
      @Context ProcessStepDefinition processStepDefinition);


  @Named("getOverviewFieldsFromIds")
  public List<OverviewFields> getOverviewFieldsFromIds(List<Long> ids) {
    List<OverviewFields> overviewFields = new ArrayList<>();
    if (ids != null) {
      return new ArrayList<>(
          (Collection<? extends OverviewFields>) overviewRepository.findAllById(ids));
    }
    return overviewFields;
  }

  @Named("getParametersFromIds")
  public List<Parameter> getParametersFromIds(List<Long> ids) {
    List<Parameter> parameterList = new ArrayList<>();
    if (ids != null) {
      for (Long id : ids) {
        parameterList.add(parameterRepository.findById((id)).orElse(null));
      }
    }
    return parameterList;
  }

  @Named("getCompanyKeyDateParametersFromIds")
  public List<CompanyKeyDateParameter> getCompanyKeyDateParametersFromIds(List<Long> ids) {
    List<CompanyKeyDateParameter> companyKeyDateParameters = new ArrayList<>();
    if (ids != null) {
      return new ArrayList<>(
          (Collection<? extends CompanyKeyDateParameter>) companyKeyDateParameterRepository.findAllById(
              ids));
    }
    return companyKeyDateParameters;
  }

  @Named("getICApprovalInstrumentTypesFromIds")
  public List<ICApprovalInstrumentType> getICApprovalInstrumentTypesFromIds(List<Long> ids) {
    List<ICApprovalInstrumentType> icApprovalInstrumentTypes = new ArrayList<>();
    if (ids != null) {
      for (Long id : ids) {
        icApprovalInstrumentTypes.add(
            icApprovalInstrumentTypeRepository.findById((id)).orElse(null));
      }
    }
    return icApprovalInstrumentTypes;
  }


  @Mapping(target = "dynamicICApprovalMandatoryFields", source = "dynamicICApprovalMandatoryFields", qualifiedByName = "getICApprovalInstrumentTypeIds")
  @Mapping(target = "dynamicSubICApprovalMandatoryFields", source = "dynamicSubICApprovalMandatoryFields", qualifiedByName = "getParametersIds")
  @Mapping(target = "dynamicCompanyKeyDatesMandatoryFields", source = "dynamicCompanyKeyDatesMandatoryFields", qualifiedByName = "getCompanyKeyDateParameterIds")
  @Mapping(target = "dynamicDealMainTermMandatoryFields", source = "dynamicDealMainTermMandatoryFields", qualifiedByName = "getParametersIds")
  @Mapping(target = "customKeyFigureFields", source = "customKeyFigureFields", qualifiedByName = "getOverviewFieldsIds")
  @Mapping(target = "customValuationAtEntryFields", source = "customValuationAtEntryFields", qualifiedByName = "getOverviewFieldsIds")
  @Mapping(target = "customOtherDealInfoFields", source = "customOtherDealInfoFields", qualifiedByName = "getOverviewFieldsIds")
  @Mapping(target = "customDealOverviewFields", source = "customDealOverviewFields", qualifiedByName = "getOverviewFieldsIds")
  @Mapping(target = "processStepDefinition", ignore = true)
  public abstract ProcessMandatoryFieldsDefinitionDto processMandatoryFieldsDefinitionToProcessMandatoryFieldsDefinitionDto(
      ProcessMandatoryFieldsDefinition processMandatoryFieldsDefinition);


  @Named("getCompanyKeyDateParameterIds")
  public List<Long> getCompanyKeyDateParameterIds(
      List<CompanyKeyDateParameter> dynamicCompanyKeyDatesMandatoryFields) {
    List<Long> dynamicCompanyKeyDatesMandatoryFieldsIds = new ArrayList<>();
    if (dynamicCompanyKeyDatesMandatoryFields != null) {
      dynamicCompanyKeyDatesMandatoryFieldsIds = dynamicCompanyKeyDatesMandatoryFields.stream()
          .map(CompanyKeyDateParameter::getId).collect(toList());
      if (dynamicCompanyKeyDatesMandatoryFieldsIds.size()
          == 1) {// if there is one element frontend date interceptor will try  to convert it to date which cause bugs
        dynamicCompanyKeyDatesMandatoryFieldsIds.add(0L);
      }
    }
    if (dynamicCompanyKeyDatesMandatoryFieldsIds.isEmpty()) {
      return null;
    }
    return dynamicCompanyKeyDatesMandatoryFieldsIds;
  }

  @Named("getOverviewFieldsIds")
  public List<Long> getOverviewFieldsIds(List<OverviewFields> customKeyFigureFields) {
    if (customKeyFigureFields != null) {
      return customKeyFigureFields.stream().map(OverviewFields::getId).collect(toList());
    } else {
      return Collections.emptyList();
    }
  }


  @Named("getICApprovalInstrumentTypeIds")
  public List<Long> getICApprovalInstrumentTypeIds(
      List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields) {
    if (dynamicICApprovalMandatoryFields != null) {
      return dynamicICApprovalMandatoryFields.stream().map(ICApprovalInstrumentType::getId)
          .collect(toList());
    } else {
      return Collections.emptyList();
    }
  }

  @Named("getParametersIds")
  public List<Long> getParametersIds(List<Parameter> dynamicSubICApprovalMandatoryFields) {
    if (dynamicSubICApprovalMandatoryFields != null) {
      return dynamicSubICApprovalMandatoryFields.stream().map(Parameter::getId).collect(toList());
    } else {
      return Collections.emptyList();
    }
  }


}
