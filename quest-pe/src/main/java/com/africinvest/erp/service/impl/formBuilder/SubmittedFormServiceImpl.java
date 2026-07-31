package com.africinvest.erp.service.impl.formBuilder;

import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldMapper;
import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldValueMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SingularValueMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.ValidationFieldsFormTask;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueDto;
import com.africinvest.erp.dto.formBuilder.SingularValueDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldValueRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.repository.workflow.ValidationFieldsFormTaskRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import com.africinvest.erp.dto.document.DocumentDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
@Service
@RequiredArgsConstructor
public class SubmittedFormServiceImpl implements ISubmittedFormService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final SubmittedFormMapper submittedFormMapper;
  private final SingularValueMapper singularValueMapper;
  private final CustomFieldValueMapper customFieldValueMapper;
  private final CustomFieldMapper customFieldMapper;
  private final SubmittedFormRepository submittedFormRepository;
  private final CustomFieldValueRepository fieldValueRepository;
  private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
  @Lazy
  private final DealRepository dealRepository;
  private final IDocumentService documentService;
  private final CustomFieldRepository customFieldRepository;
  private final DocumentSourceRepository documentSourceRepository;
  private final ObjectMapper objectMapper;

  private SubmittedForm saveFormValues(SubmittedForm newForm, SubmittedFormDto dto) {
    SubmittedForm submittedForm = submittedFormRepository.save(newForm);
    //Saving custom fields Values:
    for (CustomFieldValueDto customFieldValueDto : dto.getCustomFieldValues()) {
      CustomFieldValue fieldValue = customFieldValueMapper.customFieldValueDtoToCustomFieldValue(
          customFieldValueDto);
      fieldValue.setId(new CustomFieldValueCompositeKey(
          customFieldValueDto.getId().getCustomFieldId(),
          submittedForm.getId()
      ));
      fieldValue.setSubmittedForm(submittedForm);
      fieldValue.setCustomField(
          customFieldMapper.customFieldDtoToCustomField(customFieldValueDto.getCustomField()));
      this.setStagingFalseForDocuments(customFieldValueDto);
      fieldValue = fieldValueRepository.save(fieldValue);
      submittedForm.getCustomFieldValues().add(fieldValue);
    }

    return submittedForm;
  }

  private void setStagingFalseForDocuments(CustomFieldValueDto customFieldValueDto) {
    CustomFieldDto customFieldDto = customFieldValueDto.getCustomField();
    final List<String> dealRelatedModulesNames = Arrays.asList("ESG", "STAKEHOLDER", "SHAREHOLDER", "COMMITTEE_MEMBER", "LOAN"
    );
    String moduleName = null;
    String sectionName = null;
    CustomField customField = customFieldRepository.findById(customFieldDto.getId()).orElse(null);
    if (customField != null) {
      CustomSection customSection = customField.getParentFieldSet().getCustomForm().getCustomTabView().getCustomSection();
      moduleName = dealRelatedModulesNames.contains(customSection.getCustomFormModule().getModuleName().name())
          ? CustomFormModulesEnum.DEAL.name()
          : customSection.getCustomFormModule().getModuleName().name();
      sectionName = customSection.getSectionName();
    }
    List<SingularValueDto> values = customFieldValueDto.getValues();
    if (customFieldDto != null && customFieldDto.getFieldType() != null && customFieldDto.getFieldType() == CustomFieldTypeEnum.file
        && !values.isEmpty()) {
      for (SingularValueDto singularValueDto : values) {
        String jsonString = singularValueDto.getValue();
        if (jsonString != null && !jsonString.isEmpty()) {
          this.finalizeCustomFieldDocuments(jsonString, moduleName, sectionName);
        }
      }
    }
  }

  private void finalizeCustomFieldDocuments(String jsonString, String moduleName, String sectionName) {
    try {
      List<DocumentDto> documents = objectMapper.readValue(
              jsonString,
              new TypeReference<List<DocumentDto>>() {
              }
      );

      documentService.finalizeCustomFieldDocuments(documents, moduleName, sectionName);

    } catch (Exception e) {
      logger.error("An error occurred while finalizing custom field documents", e);
    }
  }
  private void processDocument(Long documentId, String moduleName, String sectionName) {
    DocumentSource documentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(moduleName, sectionName);
    documentService.setDocumentSource(documentId, documentSource);
  }


  private List<Long> extractDocumentIds(String jsonString) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode documentsArray = objectMapper.readTree(jsonString);
      List<Long> documentIds = new ArrayList<>();
      for (JsonNode document : documentsArray) {
        documentIds.add(document.get("id").asLong());
      }
      return documentIds;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  public List<SubmittedForm> saveAllSubmittedForms(List<SubmittedFormDto> submittedFormDtos) {
    List<SubmittedForm> submittedForms = submittedFormDtos.stream()
        .map(submittedFormDto -> {
          SubmittedForm submittedForm = submittedFormMapper.submittedFormDtoToSubmittedForm(submittedFormDto);
          Date now = new Date();
          if (submittedFormDto.getId() == null) {
            submittedForm.setSubmittedAt(now);
          }
          submittedForm.setUpdatedAt(now);
          return submittedForm;
        })
        .collect(Collectors.toList());

    List<SubmittedForm> savedSubmittedForms = submittedFormRepository.saveAll(submittedForms);

    List<CustomFieldValue> allFieldValues = new ArrayList<>();
    for (int i = 0; i < submittedFormDtos.size(); i++) {
      SubmittedFormDto dto = submittedFormDtos.get(i);
      SubmittedForm savedForm = savedSubmittedForms.get(i);

      if (dto.getCustomFieldValues() != null) {
        dto.getCustomFieldValues().forEach(customFieldValueDto -> {
          CustomFieldValue fieldValue = customFieldValueMapper.customFieldValueDtoToCustomFieldValue(customFieldValueDto);
          fieldValue.setId(new CustomFieldValueCompositeKey(
              customFieldValueDto.getId().getCustomFieldId(),
              savedForm.getId()
          ));
          fieldValue.setSubmittedForm(savedForm);
          fieldValue.setCustomField(customFieldMapper.customFieldDtoToCustomField(customFieldValueDto.getCustomField()));
          allFieldValues.add(fieldValue);
        });
      }
    }

    List<CustomFieldValue> savedFieldValues = fieldValueRepository.saveAll(allFieldValues);

    Map<Long, List<CustomFieldValue>> groupedFieldValues = savedFieldValues.stream()
        .collect(Collectors.groupingBy(fieldValue -> fieldValue.getSubmittedForm().getId()));

    savedSubmittedForms.forEach(form ->
        form.setCustomFieldValues(groupedFieldValues.getOrDefault(form.getId(), Collections.emptyList()))
    );

    return savedSubmittedForms;
  }

  @Override
  public SubmittedFormDto saveSubmittedForm(SubmittedFormDto submittedFormDto) {
    // Add/Update Submitted Form :
    SubmittedForm savedForm = saveSubmittedFormWithoutConversion(submittedFormDto);
    return submittedFormMapper.submittedFormToSubmittedFormDto(savedForm);
  }

  @Override
  public SubmittedForm saveSubmittedFormWithoutConversion(SubmittedFormDto submittedFormDto) {
    SubmittedForm submittedForm = submittedFormMapper.submittedFormDtoToSubmittedForm(
        submittedFormDto);
    // Add/Update Submitted Form :
    Date newDate = new Date();
    if (submittedFormDto.getId() == null) {
      submittedForm.setSubmittedAt(newDate);
    }
    submittedForm.setUpdatedAt(newDate);

    SubmittedForm savedForm = saveFormValues(submittedForm, submittedFormDto);
    return savedForm;
  }


  @Override
  public SubmittedForm copySubmittedForm(SubmittedFormDto dto) {
    if (dto == null) {
      return null;
    }
    SubmittedForm submittedForm = new SubmittedForm();
    Date newDate = new Date();
    submittedForm.setSubmittedAt(newDate);
    submittedForm.setUpdatedAt(newDate);
    SubmittedForm copiedForm = submittedFormRepository.save(submittedForm);

    if (dto.getCustomFieldValues() != null) {
      for (CustomFieldValueDto valueDto : dto.getCustomFieldValues()) {
        CustomFieldValue value = createNewCustomFieldValue(copiedForm, valueDto);
        copiedForm.getCustomFieldValues().add(value);
      }
    }

    return submittedFormRepository.save(copiedForm);
  }

  @Override
  public SubmittedForm updateDealFromSubmittedMandatoryFields(
      SubmittedForm dealSubmittedForm,
      SubmittedFormDto dto,
      List<OverviewFields> mandatoryCustomFields
  ) {
    if (dealSubmittedForm == null) {
      return this.copySubmittedForm(dto);
    }
    //Get the IDS of mandatory fields
    List<Long> overviewIds = mandatoryCustomFields.stream().map(OverviewFields::getId).toList();
    //KEY: Field ID, VALUE: CustomFieldValue
    Map<Long, CustomFieldValueDto> valuesMap = new HashMap<>();

    //Populate valuesMap with values related to mandatory fields
    dto.getCustomFieldValues().forEach(
        valDto -> {
          if (!valDto.getCustomField().getFieldType().equals(CustomFieldTypeEnum.retrieved_field) && overviewIds.contains(
              valDto.getCustomField().getRelatedOverviewField().getId())) {
            valuesMap.put(valDto.getId().getCustomFieldId(), valDto);
          }
        });

    //Edit old values, and delete each value used from the valuesMap
    dealSubmittedForm.getCustomFieldValues().forEach(
        valEntity -> {
          CustomFieldValueDto foundVal = valuesMap.get(valEntity.getId().getCustomFieldId());
          if (foundVal != null) {
            valEntity.getValues().clear();
            valEntity.getValues()
                .addAll(singularValueMapper.singularValueDtoListToNewSingularValueList(
                    foundVal.getValues()));
            valuesMap.remove(valEntity.getId().getCustomFieldId());
          }
        }
    );

    //If valuesMap is still not empty, then add the remaining values to the submittedForm
    if (valuesMap.size() > 0) {
      List<CustomFieldValue> extraValues = new ArrayList<>(
          valuesMap
              .values()
              .stream()
              .map(valDto -> createNewCustomFieldValue(dealSubmittedForm, valDto))
              .toList()
      );
      dealSubmittedForm.getCustomFieldValues().addAll(extraValues);
    }

    return submittedFormRepository.save(dealSubmittedForm);
  }

  private CustomFieldValue createNewCustomFieldValue(
      SubmittedForm dealSubmittedForm,
      CustomFieldValueDto valDto
  ) {
    CustomFieldValue newValue = new CustomFieldValue();
    newValue.setId(new CustomFieldValueCompositeKey(
        valDto.getId().getCustomFieldId(),
        dealSubmittedForm.getId())
    );
    newValue.setSubmittedForm(dealSubmittedForm);
    newValue.setCustomField(customFieldMapper.customFieldDtoToCustomField(valDto.getCustomField()));
    this.setStagingFalseForDocuments(valDto);
    newValue.setValues(valDto
        .getValues()
        .stream()
        .map(v -> singularValueMapper.singularValueDtoToNewSingularValue(v))
        .collect(Collectors.toList()));

    return newValue;
  }

  @Override
  public SubmittedForm updateSubmittedForm(SubmittedForm submittedForm, SubmittedFormDto dto) {
    if (dto == null) {
      return null;
    }
    Date newDate = new Date();
    if (submittedForm == null) {
      submittedForm = new SubmittedForm();
      submittedForm.setSubmittedAt(newDate);
    }
    submittedForm.setUpdatedAt(newDate);
    SubmittedForm copiedForm = submittedFormRepository.save(submittedForm);
    submittedForm.setCustomFieldValues(new ArrayList<>());
    if (dto.getCustomFieldValues() != null) {
      for (CustomFieldValueDto valueDto : dto.getCustomFieldValues()) {
        CustomFieldValue value = createNewCustomFieldValue(copiedForm, valueDto);
        copiedForm.getCustomFieldValues().add(value);
      }
    }

    return submittedFormRepository.save(copiedForm);
  }

  @Override
  public SubmittedFormDto getSubmittedCustomKeyFiguresByDealId(Long dealId) {
    Deal dealById = dealRepository.findById(dealId).orElse(null);
    if (dealById == null) {
      return null;
    }
    if (dealById.getCustomKeyFigures() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(dealById.getCustomKeyFigures());
  }

  @Override
  public SubmittedFormDto getSubmittedCustomValuationAtEntryByDealId(Long dealId) {
    Deal dealById = dealRepository.findById(dealId).orElse(null);
    if (dealById == null) {
      return null;
    }
    if (dealById.getCustomValuationAtEntry() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(
        dealById.getCustomValuationAtEntry());
  }

  @Override
  public SubmittedFormDto getSubmittedCustomDealInfoByDealId(Long dealId) {
    Deal dealById = dealRepository.findById(dealId).orElse(null);
    if (dealById == null) {
      return null;
    }
    if (dealById.getCustomDealInfo() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(dealById.getCustomDealInfo());
  }

  @Override
  public SubmittedFormDto getSubmittedCustomDealOverviewByDealId(Long dealId) {
    Deal dealById = dealRepository.findById(dealId).orElse(null);
    if (dealById == null) {
      return null;
    }
    if (dealById.getSubmittedForm() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(dealById.getSubmittedForm());
  }

  @Override
  public SubmittedFormDto getSubmittedCustomKeyFiguresByValidationTaskId(Long validationTaskId) {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository
        .findById(validationTaskId)
        .orElse(null);
    if (validationFieldsFormTask == null) {
      return null;
    }
    if (validationFieldsFormTask.getFieldsFormTask().getTaskFormFields().getDealFields()
        .getCustomKeyFigures() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(validationFieldsFormTask
        .getFieldsFormTask()
        .getTaskFormFields()
        .getDealFields()
        .getCustomKeyFigures()
    );
  }

  @Override
  public SubmittedFormDto getSubmittedCustomValuationAtEntryByValidationTaskId(
      Long validationTaskId) {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository
        .findById(validationTaskId)
        .orElse(null);
    if (validationFieldsFormTask == null) {
      return null;
    }
    if (validationFieldsFormTask.getFieldsFormTask().getTaskFormFields().getDealFields()
        .getCustomValuationAtEntry() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(validationFieldsFormTask
        .getFieldsFormTask()
        .getTaskFormFields()
        .getDealFields()
        .getCustomValuationAtEntry()
    );
  }

  @Override
  public SubmittedFormDto getSubmittedCustomDealInfoByValidationTaskId(Long validationTaskId) {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository
        .findById(validationTaskId)
        .orElse(null);
    if (validationFieldsFormTask == null) {
      return null;
    }
    if (validationFieldsFormTask.getFieldsFormTask().getTaskFormFields().getDealFields()
        .getCustomDealInfo() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(validationFieldsFormTask
        .getFieldsFormTask()
        .getTaskFormFields()
        .getDealFields()
        .getCustomDealInfo()
    );
  }

  @Override
  public SubmittedFormDto getSubmittedCustomDealOverviewByValidationTaskId(Long validationTaskId) {
    ValidationFieldsFormTask validationFieldsFormTask = validationFieldsFormTaskRepository.findById(
        validationTaskId).orElse(null);
    if (validationFieldsFormTask == null) {
      return null;
    }
    if (validationFieldsFormTask.getFieldsFormTask().getTaskFormFields().getDealFields()
        .getCustomDealOverview() == null) {
      return null;
    }
    return submittedFormMapper.submittedFormToSubmittedFormDto(validationFieldsFormTask
        .getFieldsFormTask()
        .getTaskFormFields()
        .getDealFields()
        .getCustomDealOverview()
    );
  }


}