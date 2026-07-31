package com.africinvest.erp.service.impl.overviewFields;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.FieldsConfiguration;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import com.africinvest.erp.dto.formBuilder.RelatedCustomFieldInfoDto;
import com.africinvest.erp.dto.parameter.EnvironmentConfigurationDto;
import com.africinvest.erp.dto.parameter.EnvironmentFieldsDto;
import com.africinvest.erp.dto.parameter.EnvironmentOverviewFieldsDto;
import com.africinvest.erp.dto.workflow.EnvironmentOverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewConfigurationDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsStatusConfigurationDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.FieldsConfigurationEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.overviewFields.IOverviewFieldsService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OverviewFieldsServiceImpl implements IOverviewFieldsService {

  private final OverviewFieldsRepository overviewFieldsRepository;
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;
  private final OverviewConfigurationMapper overviewConfigurationMapper;
  private final EnvironmentOverviewFieldsMapper environmentOverviewFieldsMapper;
  private final EnvironmentFieldsMapper environmentFieldsMapper;
  private final EnvironmentFieldsRepository environmentFieldsRepository;
  private final StatusRepository statusRepository;
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsMapper environmentOverviewFieldsConfigurationEnvironmentFieldsMapper;
  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;

  private final IWorkflowService workflowService;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final CustomFormRepository customFormRepository;

  private final OverviewFieldsStatusConfigurationRepository overviewFieldsStatusConfigurationRepository;

  private final FieldsConfigurationRepository fieldsConfigurationRepository;
  private final FieldsConfigurationMapper fieldsConfigurationMapper;
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository;


  private static void generateCustomFormMap(List<CustomField> fields, Map<Long, RelatedCustomFieldInfoDto> relatedCustomFieldsetMap,
      String lang) {
    for (CustomField field : fields) {
      SubModuleScopeEnum scope = field.getParentFieldSet().getCustomForm().getEntityScope();
      Boolean isCustomField =
          scope == null || (!scope.equals(SubModuleScopeEnum.KEY_FIGURES) && !scope.equals(SubModuleScopeEnum.VALUATION_AT_ENTRY));
      relatedCustomFieldsetMap.put(
          field.getRelatedEnvironmentOverviewField().getId(),
          new RelatedCustomFieldInfoDto(lang.equals("en") ? field.getFieldName() : field.getFrenchFieldName(),
              field.getParentFieldSet().getFieldsetName(), isCustomField)
      );
    }
  }

  @Override
  public OverviewConfigurationDto getOverviewConfigurationByWorkflow(Long workflowDefinitionId,
      Integer revisionId, String lang)
      throws WorkflowDefinitionNotFoundException {
    OverviewConfigurationDto dto = new OverviewConfigurationDto();
    WorkflowDefinition workflowDefinition;
    if (workflowDefinitionId == null) {
      workflowDefinition = workflowService.getLastUsedWorkflowDefinition();
    } else {
      workflowDefinition = workflowDefinitionRepository.findById(workflowDefinitionId).orElse(null);
    }

    List<CustomForm> customForms = customFormRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);
    Set<CustomFieldset> dealFieldSets = customForms.stream()
        .flatMap(customForm -> customForm.getFieldSets().stream())
        .collect(Collectors.toSet());

    Optional<CustomForm> companyCustomForm = customFormRepository
        .findFirstByEntityScope(SubModuleScopeEnum.COMPANY_PROFILE);

    Map<Long, RelatedCustomFieldInfoDto> relatedCustomFieldsetMap = new HashMap<>();
    for (CustomFieldset fieldSet : dealFieldSets) {
      SubModuleScopeEnum scope = fieldSet.getCustomForm().getEntityScope();
      Boolean isCustomField =
          scope == null || (!scope.equals(SubModuleScopeEnum.KEY_FIGURES) && !scope.equals(SubModuleScopeEnum.VALUATION_AT_ENTRY));
      for (CustomField field : fieldSet.getFields()) {
        if (field.getFieldType().equals(CustomFieldTypeEnum.retrieved_field)) {
          continue;
        }
        relatedCustomFieldsetMap.put(
            field.getRelatedOverviewField().getId(),
            new RelatedCustomFieldInfoDto(lang.equals("en") ? field.getFieldName() : field.getFrenchFieldName(), fieldSet.getFieldsetName(),
                isCustomField)
        );
      }
    }
    if (companyCustomForm.isPresent()) {
      for (CustomFieldset fieldSet : companyCustomForm.get().getFieldSets()) {
        for (CustomField field : fieldSet.getFields()) {
          relatedCustomFieldsetMap.put(
              field.getRelatedOverviewField().getId(),
              new RelatedCustomFieldInfoDto(lang.equals("en") ? field.getFieldName() : field.getFrenchFieldName(),
                  fieldSet.getFieldsetName(), true)
          );
        }
      }
    }

    List<Status> enabledStatus = workflowDefinition.getStatusGroup().getStatus();
    List<String> enabledStatusIds = enabledStatus.stream()
        .map(status -> status.getId().toString())
        .collect(Collectors.toList());

    List<OverviewFieldsDto> dtos = new ArrayList<>();
    for (OverviewFields overviewFields : findOverviewFieldsFromRepository(revisionId)) {
      OverviewFieldsDto convertedOverviewFields = overviewConfigurationMapper.overviewFieldsToOverviewFieldsDto(
          overviewFields);
      convertedOverviewFields.getFieldConfigurationByStatus().keySet()
          .removeIf(status -> !enabledStatusIds.contains(status));
      RelatedCustomFieldInfoDto relatedCustomFieldInfoDto = relatedCustomFieldsetMap.get(convertedOverviewFields.getId());
      if (relatedCustomFieldInfoDto != null) {
        convertedOverviewFields.setCustomField(relatedCustomFieldInfoDto.getIsCustomField());

        convertedOverviewFields.setRelatedCustomFieldsetName(relatedCustomFieldInfoDto.getFieldsetName());
        convertedOverviewFields.setLabel(relatedCustomFieldInfoDto.getTranslatedFieldName());
      }
      dtos.add(convertedOverviewFields);
    }

    dto.setOverviewFieldsConfiguration(dtos);

    for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
      dto.getStatusList().add(workflowDefinitionMapper.statusToStatusDto(status));
    }
    return dto;
  }

  @Override
  public EnvironmentOverviewConfigurationDto getEnvironmentOverviewFieldsConfigurations(String lang) {
    EnvironmentOverviewConfigurationDto overviewConfigurationDto = new EnvironmentOverviewConfigurationDto();
    List<EnvironmentOverviewFieldsDto> dtos = new ArrayList<>();
    List<EnvironmentFieldsDto> environmentFields = environmentFieldsMapper.fieldsEnvironmentListToFieldsEnvironmentListDto(
        environmentFieldsRepository.findAll());
    List<CustomField> customFields = getCustomFieldsByScope(SubModuleScopeEnum.COMPANY_PROFILE);

    List<CustomField> customFields1 = getDealOverviewCustomFields();

    Map<Long, RelatedCustomFieldInfoDto> relatedCustomFieldsetMap = new HashMap<>();
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> environmentOverviewFieldsConfigurationEnvironmentFields = findEnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepositoryFromRepository();
    generateCustomFormMap(customFields, relatedCustomFieldsetMap, lang);
    generateCustomFormMap(customFields1, relatedCustomFieldsetMap, lang);

    List<EnvironmentOverviewFields> environmentOverviewFieldsList = findEnvironmentOverviewFieldsFromRepository();
    for (EnvironmentOverviewFields environmentOverviewFields : environmentOverviewFieldsList) {
      EnvironmentOverviewFieldsDto environmentFieldsDto = environmentOverviewFieldsMapper.overviewFieldsEnvironmentToOverviewFieldsEnvironmentDto(
          environmentOverviewFields);

      environmentOverviewFieldsConfigurationEnvironmentFields.stream()
          .filter(environmentOverviewFieldsConfiguration -> environmentOverviewFieldsConfiguration.getEnvironmentOverviewFields()
              .equals(environmentOverviewFields))
          .forEach(environmentOverviewFieldsConfiguration1 -> {
//                Map<String, EnvironmentConfigurationDto> fieldConfigurationByEnv = new HashMap<String, EnvironmentConfigurationDto>();
            EnvironmentConfigurationDto environmentConfigurationDto = new EnvironmentConfigurationDto();
            environmentConfigurationDto.setEnvironmentId(environmentOverviewFieldsConfiguration1.getId().getEnvironmentFieldsId());
            environmentConfigurationDto.setDisplayed(environmentOverviewFieldsConfiguration1.isDisplayed());
            environmentConfigurationDto.setMandatory(environmentOverviewFieldsConfiguration1.isMandatory());
//                fieldConfigurationByEnv.put(environmentOverviewFieldsConfiguration1.getEnvironmentFields().getId().toString(),environmentConfigurationDto);
            environmentFieldsDto.getFieldConfigurationByEnv()
                .put(environmentOverviewFieldsConfiguration1.getEnvironmentFields().getId().toString(), environmentConfigurationDto);
          });
      RelatedCustomFieldInfoDto relatedCustomFieldInfo = relatedCustomFieldsetMap.get(environmentFieldsDto.getId());
      if (relatedCustomFieldInfo != null) {
        environmentFieldsDto.setCustomField(relatedCustomFieldInfo.getIsCustomField());
        environmentFieldsDto.setRelatedCustomFieldsetName(relatedCustomFieldInfo.getFieldsetName());
        environmentFieldsDto.setLabel(relatedCustomFieldInfo.getTranslatedFieldName());
      }
      dtos.add(environmentFieldsDto);
    }
    overviewConfigurationDto.setOverviewFieldsConfiguration(dtos);
    overviewConfigurationDto.setEnvironmentFields(environmentFields);
    return overviewConfigurationDto;
  }

  //  @Override
//  public EnvironmentOverviewConfigurationDto getEnvironmentOverviewFieldsConfigurations() {
//    EnvironmentOverviewConfigurationDto overviewConfigurationDto =new EnvironmentOverviewConfigurationDto();
//    List<EnvironmentOverviewFieldsConfigurationEnvironmentFieldsDto> dtos = new ArrayList<>();
//    List<EnvironmentFieldsDto> environmentFields=environmentFieldsMapper.fieldsEnvironmentListToFieldsEnvironmentListDto(environmentFieldsRepository.findAll());
//    List<CustomField> customFields=getCustomFieldsByScope(SubModuleScopeEnum.COMPANY_PROFILE);
//    Map<Long, String> relatedCustomFieldsetMap = new HashMap<>();
//
//    generateCustomFormMap(customFields, relatedCustomFieldsetMap);
//
//    for (EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields :
//            findEnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepositoryFromRepository()) {
//      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsDto environmentFieldsDto =
//              environmentOverviewFieldsConfigurationEnvironmentFieldsMapper
//                      .environmentOverviewFieldsConfigurationEnvironmentFieldsToEnvironmentOverviewFieldsConfigurationEnvironmentFieldsDto(environmentOverviewFieldsConfigurationEnvironmentFields);
//      String customFieldset = relatedCustomFieldsetMap.get(environmentFieldsDto.getEnvironmentOverviewFields().getId());
//      if (customFieldset != null) {
//        environmentFieldsDto.getEnvironmentOverviewFields().setCustomField(true);
//        environmentFieldsDto.getEnvironmentOverviewFields().setRelatedCustomFieldsetName(customFieldset);
//      }
//      dtos.add(environmentFieldsDto);
//    }
//    overviewConfigurationDto.setOverviewFieldsConfiguration(dtos);
//    overviewConfigurationDto.setEnvironmentFields(environmentFields);
//    return overviewConfigurationDto;
//  }
  public List<CustomField> getCustomFieldsByScope(SubModuleScopeEnum scope) {
    List<CustomField> customFields = new ArrayList<>();

    CustomForm customForm = customFormRepository.findFirstByEntityScope(scope).orElse(null);
    if (customForm != null) {
      for (CustomFieldset fieldSet : customForm.getFieldSets()) {
        customFields.addAll(fieldSet.getFields());
      }
    }
    return customFields;
  }

  public List<CustomField> getDealOverviewCustomFields() {
    List<CustomForm> customForms = customFormRepository.findByParentModuleAndSectionName("DEAL.DEAL_ITEMS.PROFILE",
        CustomFormModulesEnum.DEAL);

    return customForms.stream()
        .flatMap(customForm -> customForm.getFieldSets().stream())
        .flatMap(customFieldSet -> customFieldSet.getFields().stream()
            .filter(customField -> !customField.getFieldType().equals(CustomFieldTypeEnum.retrieved_field)))
        .toList();
  }

  List<EnvironmentOverviewFields> findEnvironmentOverviewFieldsFromRepository() {
    return environmentOverviewFieldsRepository.findAll();

  }

  List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> findEnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepositoryFromRepository() {
    return environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.findAll();

  }

  List<OverviewFields> findOverviewFieldsFromRepository(Integer revisionId) {
    if (revisionId == null) {
      return overviewFieldsRepository.findAll().stream().filter(overviewFields -> overviewFields.getMandatoryFieldsEnum() != null).toList();
    } else {
      return overviewFieldsRepository.findAllAtSpecificRevision(revisionId).stream()
          .filter(overviewFields -> overviewFields.getMandatoryFieldsEnum() != null).toList();
    }
  }


  @Override
  public OverviewConfigurationDto saveOverviewConfigurationDto(
      List<OverviewFieldsDto> configurationDto) {
    List<OverviewFields> overviewFields = new ArrayList<>();
    for (OverviewFieldsDto overviewFieldsDto : configurationDto) {
      OverviewFields savedOverviewFields = overviewFieldsRepository
          .save(overviewConfigurationMapper.overviewFieldsDtoToOverviewFields(overviewFieldsDto));
      List<OverviewFieldsStatusConfiguration> children = new ArrayList<>();
      for (OverviewFieldsStatusConfigurationDto overviewConfig : overviewFieldsDto
          .getOverviewStatusConfigurationList()) {
        OverviewFieldsStatusConfiguration child = overviewConfigurationMapper
            .overviewFieldsStatusConfigurationDtoToOverviewFieldsStatusConfiguration(
                overviewConfig);
        child.setAssociatedField(savedOverviewFields);
        children.add(child);
      }
      savedOverviewFields.setLastModification(new Date());
      overviewFieldsStatusConfigurationRepository.saveAll(children);

      overviewFields.add(savedOverviewFields);

    }
    overviewFieldsRepository.saveAll(overviewFields);
    return null;
  }

  @Override
  public EnvironmentOverviewConfigurationDto saveAboutCompanyConfigurationDto(
      List<EnvironmentOverviewFieldsDto> configurationDto) {
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configsToBeUpdated = new ArrayList<>();

    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> environmentOverviewFieldsConfigurationEnvironmentFields = new ArrayList<>();
    environmentOverviewFieldsConfigurationEnvironmentFields = environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.findAll();

    for (EnvironmentOverviewFieldsDto overviewFieldsDto : configurationDto) {
//      EnvironmentOverviewFields savedOverviewFields = environmentOverviewFieldsRepository
//              .save(environmentOverviewFieldsMapper.overviewFieldsEnvironmentDtoToOverviewFieldsEnvironment(overviewFieldsDto));
//      List<EnvironmentConfigurationDto> children = new ArrayList<>();
      for (EnvironmentConfigurationDto overviewConfig : overviewFieldsDto
          .getEnvironmentConfigurationList()) {
//        EnvironmentConfigurationDto child = overviewConfigurationMapper
//                .overviewFieldsStatusConfigurationDtoToOverviewFieldsStatusConfiguration(
//                        overviewConfig);
//        child.setAssociatedField(savedOverviewFields);
//        children.add(child);
        EnvironmentOverviewFieldsConfigurationEnvironmentFields foundElement =
            getElementById(environmentOverviewFieldsConfigurationEnvironmentFields, overviewFieldsDto.getId(),
                overviewConfig.getEnvironmentId());
        foundElement.setDisplayed(overviewConfig.isDisplayed());
        foundElement.setMandatory(overviewConfig.isMandatory());
        configsToBeUpdated.add(foundElement);
      }
      environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(configsToBeUpdated);
//      savedOverviewFields.setLastModification(new Date());
//      overviewFieldsStatusConfigurationRepository.saveAll(children);

//      overviewFields.add(savedOverviewFields);

    }
//    overviewFieldsRepository.saveAll(overviewFields);
    return null;
  }

  public EnvironmentOverviewFieldsConfigurationEnvironmentFields getElementById(
      List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> list, Long environmentOverviewFieldsId, Long environmentFieldsId) {
    for (EnvironmentOverviewFieldsConfigurationEnvironmentFields element : list) {
      if (element.getId().getEnvironmentOverviewFieldsId().equals(environmentOverviewFieldsId) &&
          element.getId().getEnvironmentFieldsId().equals(environmentFieldsId)) {
        return element;
      }
    }
    return null;
  }

  @Override
  public FieldsConfigurationDto getFieldsConfigurationByKey(FieldsConfigurationEnum key) {
    FieldsConfiguration config = fieldsConfigurationRepository.findByFieldKey(key);
    return config != null ? fieldsConfigurationMapper.fieldsConfigurationToFieldsConfigurationDto(
        config) : null;
  }


}
