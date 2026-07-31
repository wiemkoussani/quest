package com.africinvest.erp.service.impl.formBuilder;

import com.africinvest.erp.converters.mappers.formBuilder.*;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.formBuilder.*;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.ModuleScopeEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedEntityEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.*;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityListenerService;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.erp.service.formBuilder.IDealFormBuilderService;
import com.africinvest.erp.service.formBuilder.IFormBuilderVisibilityService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.impl.ComplianceRule.ComplianceEntityCustomFieldService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FormBuilderServiceImpl implements FormBuilderService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CustomFormMapper customFormMapper;
  private final CustomFieldSetMapper customFieldSetMapper;
  private final CustomFieldMapper customFieldMapper;
  private final CustomFormRepository formRepository;
  private final CustomFieldSetRepository fieldSetRepository;
  private final CustomFieldRepository fieldRepository;
  private final FieldOptionRepository optionRepository;
  private final SubmittedFormMapper submittedFormMapper;
  private final OverviewFieldsRepository overviewFieldsRepository;
  private final ComplianceEntityCustomFieldService complianceEntityCustomFieldService;
  @Lazy
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final ISubmittedFormService submittedFormService;
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;
  private final CustomFormModuleRepository customFormModuleRepository;
  private final CustomSectionRepository customSectionRepository;
  private final CustomTabViewRepository customTabViewRepository;
  private final CustomFormModuleMapper customFormModuleMapper;
  private final CustomSectionMapper customSectionMapper;
  private final CustomTabViewMapper customTabViewMapper;
  private final CustomFormRepository customFormRepository;
  private final IDealOpportunityListenerService dealOpportunityListenerService;
  private final CustomFieldValueRepository fieldValueRepository;
  private final VisibilityConfigurationRepository visibilityConfigurationRepository;
  private final IDealFormBuilderService dealFormBuilderService;
  private final IFormBuilderVisibilityService formBuilderVisibilityService;
  private final EntityManager entityManager;
  private final DocumentSourceRepository documentSourceRepository;
  private final DocumentRepository documentRepository;

  @Override
  public CustomFormDto getCustomFormById(Long formID) {

    CustomForm customForm = formRepository.findById(formID).orElse(null);
    CustomFormDto customFormDto = null;
    if (customForm != null) {
      customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
    }
    return customFormDto;
  }

  @Override
  public CustomFormDto getCustomFormByEntityScope(SubModuleScopeEnum scope) {

    CustomForm customForm = formRepository.findFirstByEntityScope(scope).orElse(null);

    CustomFormDto customFormDto = null;
    if (customForm != null) {
      customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
    }
    return customFormDto;
  }

  @Override
  public CustomFormDto getCustomFormByEntityScope(SubModuleScopeEnum scope, Long entityId) {
    CustomForm customForm = formRepository.findFirstByEntityScope(scope).orElse(null);

    CustomFormDto customFormDto = null;
    if (customForm != null) {
      customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
      customFormDto.setCustomFormVisibilityMap(
          formBuilderVisibilityService.getCustomFormVisibilityMapDto(customForm, entityId));


    }
    return customFormDto;
  }

  @Override
  public CustomFormDto getCustomFormByTabViewId(Long tabViewId, Long entityId) {
    CustomTabView customTabView = customTabViewRepository.findById(tabViewId).orElse(null);
    CustomForm customForm = customTabView == null ? null : customTabView.getCustomForm();

    CustomFormDto customFormDto = null;
    if (customForm != null) {
      customFormDto = customFormMapper.customFormToCustomFormDto(customForm);
      customFormDto.setCustomFormVisibilityMap(
          formBuilderVisibilityService.getCustomFormVisibilityMapDto(customForm, entityId));


    }
    return customFormDto;
  }

  @Override
  @Transactional
  public CustomTabViewDto addNewCustomTabView(Long customSectionId, CustomTabViewDto customTabViewDto) {
    CustomSection customSection = customSectionRepository.findById(customSectionId).orElse(null);
    CustomTabView savedTabView = null;
    if (customSection != null) {
      CustomForm savedForm;
      CustomForm newForm = new CustomForm();
      Date date = new Date();
      newForm.setCreatedAt(date);
      newForm.setParentModule(customSection.getCustomFormModule().getModuleName());
      newForm.setUpdatedAt(date);
      savedForm = customFormRepository.save(newForm);

      CustomTabView customTabView = customTabViewMapper.customTabViewDtoToCustomTabView(customTabViewDto);
      customTabView.setCustomSection(customSection);
      customTabView.setCustomForm(savedForm);
      savedTabView = customTabViewRepository.save(customTabView);
      customSection.getCustomTabViews().add(savedTabView);
    }
    return customTabViewMapper.customTabViewToCustomTabViewDto(savedTabView);
  }

  @Override
  @Transactional
  public CustomTabViewDto updateCustomTabView(CustomTabViewDto customTabViewDto) {
    if (customTabViewDto.getId() == null) {
      return null;
    }
    CustomTabView customTabView = customTabViewRepository.findById(customTabViewDto.getId()).orElse(null);

    customTabViewMapper.customTabViewDtoToCustomTabView(customTabView, customTabViewDto);

    return customTabViewMapper.customTabViewToCustomTabViewDto(customTabView);
  }

  @Override
  @Transactional
  public CustomSectionDto updateCustomSection(Long customFormModuleId, CustomSectionDto customSectionDto) {
    CustomFormModule customFormModule = customFormModuleRepository.findById(customFormModuleId).orElse(null);
    CustomSection savedCustomSection = null;
    String oldSectionName = null;
    if (customSectionDto.getId() != null) {
      oldSectionName = customSectionRepository.findById(customSectionDto.getId()).get().getSectionName();

    }
    if (customFormModule != null) {
      if (customSectionDto.getSectionsOrder() != null) {
        customFormModule.getCustomSections().forEach(customSection -> {
          int newOrder = getNewOrder(customSectionDto, customSection);
          if (newOrder != -1) {
            customSection.setSectionOrder(newOrder);
          }
        });
      }
      CustomSection customSection = customSectionMapper.customSectionDtoToCustomSection(customSectionDto);
      customSection.setCustomFormModule(customFormModule);
      savedCustomSection = customSectionRepository.save(customSection);
      customFormModule.getCustomSections().add(savedCustomSection);
      updateAccessRights(savedCustomSection, customSectionDto.getId(), oldSectionName);
      this.insertNewDocumentSource(savedCustomSection, customFormModule, oldSectionName);
    }
    return customSectionMapper.customSectionToCustomSectionDto(savedCustomSection);
  }

  private void insertNewDocumentSource(CustomSection customSection, CustomFormModule customFormModule, String oldSectionName) {

    final List<String> dealRelatedModulesNames = Arrays.asList("ESG", "STAKEHOLDER", "SHAREHOLDER", "COMMITTEE_MEMBER", "LOAN"
    );
    String moduleName = customFormModule.getModuleName().name();
    String sectionName = customSection.getSectionName();
    if (dealRelatedModulesNames.contains(moduleName)) {
      moduleName = CustomFormModulesEnum.DEAL.name();
    }
    DocumentSource existingDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(
        moduleName, sectionName);
    DocumentSource existingOldNameDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(
        moduleName, oldSectionName);
    if (existingDocSource != null) {
      return;
    }
    if (existingOldNameDocSource != null) {
      existingOldNameDocSource.setSectionName(sectionName);
      documentSourceRepository.save(existingOldNameDocSource);
    } else {
      DocumentSource documentSource = new DocumentSource(customFormModule.getModuleName().name(), customSection.getSectionName());
      documentSourceRepository.save(documentSource);
    }
  }

  public void updateAccessRights(CustomSection savedCustomSection, Long customSectionId, String oldSectionName) {
    if (customSectionId == null) {
      accessRightsDefaultService.addCustomSectionAndUpdateCustomSectionOrder(savedCustomSection);
    } else {
      accessRightsDefaultService.updateAccessRightsSectionAndUpdateCustomSectionOrder(savedCustomSection, oldSectionName);
    }

  }

  private int getNewOrder(CustomSectionDto customSectionDto, CustomSection customSection) {
    AtomicInteger res = new AtomicInteger(-1);
    customSectionDto.getSectionsOrder().forEach(customSectionOrderDto -> {
      if (customSection.getId().equals(customSectionOrderDto.getId())) {
        res.set(customSectionOrderDto.getOrder());
      }
    });
    return res.get();
  }

  @Override
  @Transactional
  public void deleteTabView(Long customTabViewId) {
    CustomTabView customTabViewToBeDeleted = customTabViewRepository.findById(customTabViewId).orElse(null);
    if (customTabViewToBeDeleted != null) {
      List<Long> fieldsToDelete = customTabViewToBeDeleted.getCustomForm().getFieldSets().stream()
          .flatMap(fieldset -> fieldset.getFields().stream())
          .map(CustomField::getId)
          .collect(Collectors.toList());
      this.deleteCustomFields(fieldsToDelete, true);
      this.deleteCustomFieldsets(customTabViewToBeDeleted.getCustomForm().getFieldSets().stream().map(CustomFieldset::getId).toList());
      customFormRepository.delete(customTabViewToBeDeleted.getCustomForm());
      customTabViewRepository.delete(customTabViewToBeDeleted);
    }
  }

  @Override
  @Transactional
  public void deleteCustomSection(Long customSectionId) {
    CustomSection customSectionToBeDeleted = customSectionRepository.findById(customSectionId).orElse(null);
    if (customSectionToBeDeleted != null) {
      List<CustomTabView> customTabViewsToBeDeleted = customSectionToBeDeleted.getCustomTabViews();

      List<Long> fieldSetIdsToDelete = new ArrayList<>();
      List<Long> fieldsToDelete = new ArrayList<>();

      for (CustomTabView customTabView : customTabViewsToBeDeleted) {
        CustomForm customForm = customTabView.getCustomForm();
        if (customForm != null) {
          customForm.getFieldSets().forEach(fieldset -> {
            fieldSetIdsToDelete.add(fieldset.getId());
            fieldset.getFields().forEach(field -> fieldsToDelete.add(field.getId()));
          });
        }
      }

      this.deleteCustomFields(fieldsToDelete, true);
      this.deleteCustomFieldsets(fieldSetIdsToDelete);

      customFormRepository.deleteAll(customTabViewsToBeDeleted.stream()
          .map(CustomTabView::getCustomForm)
          .collect(Collectors.toSet()));
      this.deleteDocumentSourceRelatedTocustomSection(customSectionToBeDeleted, customSectionToBeDeleted.getCustomFormModule());
      customTabViewRepository.deleteAll(customTabViewsToBeDeleted);
      deleteCustomSectionFromAccessRights(customSectionToBeDeleted);
      customSectionRepository.delete(customSectionToBeDeleted);
    }
  }

  public void deleteDocumentSourceRelatedTocustomSection(CustomSection customSection, CustomFormModule customFormModule) {

    final List<String> dealRelatedModulesNames = Arrays.asList("ESG", "STAKEHOLDER", "SHAREHOLDER", "COMMITTEE_MEMBER", "LOAN"
    );
    String moduleName = customFormModule.getModuleName().name();
    String sectionName = customSection.getSectionName();
    if (dealRelatedModulesNames.contains(moduleName)) {
      moduleName = CustomFormModulesEnum.DEAL.name();
    }
    DocumentSource existingDocSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName(
        moduleName, sectionName);

    if (existingDocSource == null) {
      return;
    }
    List<Document> documentList = new ArrayList<>();
    existingDocSource.getDocuments().forEach(document -> {
      document.setDocumentSource(null);
      documentList.add(document);
    });
    documentRepository.saveAll(documentList);
    documentSourceRepository.deleteById(existingDocSource.getId());
  }

  public void deleteCustomSectionFromAccessRights(CustomSection customSectionToBeDeleted) {
    accessRightsDefaultService.removeCustomSection(customSectionToBeDeleted);
  }

  @Override
  public CustomFormModuleDetailsDto getCustomFormModuleDetailsByName(CustomFormModulesEnum moduleName) {
    CustomFormModule customFormModule = customFormModuleRepository.findByModuleName(moduleName);
    return customFormModuleMapper.customFormModuleToCustomFormModuleDetailsDto(customFormModule);
  }

  @Override
  public List<CustomFormModuleDetailsDto> getCustomFormModuleDetailsByModuleNameList(List<CustomFormModulesEnum> moduleNameList) {
    List<CustomFormModule> customFormModuleList = customFormModuleRepository.findByModuleNameIsIn(moduleNameList);
    return customFormModuleMapper.customFormModuleListToCustomFormModuleDetailsDtoList(customFormModuleList);
  }

  @Override
  @Transactional
  public CustomTabViewValuesDto saveCustomTabViewValues(CustomTabViewValuesDto customTabViewValuesDto) throws ClassNotFoundException {
    CustomTabView customTabView = customTabViewRepository.findById(customTabViewValuesDto.getId()).orElse(null);
    if (customTabView != null) {
      // Get the entity class dynamically
      Class clazz = Class.forName(customTabView.getCustomSection().getCustomFormModule().getCanonicalName());
      CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
      CriteriaQuery query = criteriaBuilder.createQuery(clazz);
      Root root = query.from(clazz);
      query.select(root);
      query.where(criteriaBuilder.equal(root.get("id"), customTabViewValuesDto.getEntityId()));

      TypedQuery typedQuery = entityManager.createQuery(query);

      if (typedQuery.getResultList().size() == 1) {
        Object entity = typedQuery.getResultList().get(0);

        // Save the SubmittedForm
        SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(customTabViewValuesDto.getSubmittedForm());

        // Set the submittedForm on the entity using reflection
        try {
          Method setSubmittedFormMethod = clazz.getMethod("setSubmittedForm", SubmittedForm.class);
          setSubmittedFormMethod.invoke(entity, submittedForm);

          PropertyDescriptor auditRelatedDesc = BeanUtils.getPropertyDescriptor(clazz, "auditRelated");

          PropertyDescriptor auditFieldDesc = BeanUtils.getPropertyDescriptor(clazz, "auditField");

          if (auditRelatedDesc != null) {
            Method getAuditRelatedMethod = auditRelatedDesc.getReadMethod();

            Boolean currentAuditRelated = (Boolean) getAuditRelatedMethod.invoke(entity);

            // Negate the value
            Boolean newAuditRelated = (currentAuditRelated != null && !currentAuditRelated);

            // Explicitly set a field to mark the entity as dirty
            Method setUpdatedAtMethod = auditRelatedDesc.getWriteMethod();
            setUpdatedAtMethod.invoke(entity, newAuditRelated);
          }

          if (auditFieldDesc != null) {
            Method getAuditRelatedMethod = auditFieldDesc.getReadMethod();

            Boolean currentAuditRelated = (Boolean) getAuditRelatedMethod.invoke(entity);

            // Negate the value
            boolean newAuditRelated = (currentAuditRelated != null && !currentAuditRelated);

            // Explicitly set a field to mark the entity as dirty
            Method setUpdatedAtMethod = auditFieldDesc.getWriteMethod();
            setUpdatedAtMethod.invoke(entity, newAuditRelated);
          }

          // Save the entity back to the database (if needed)
          entityManager.merge(entity);

          // Synchronize deal opportunities with the updated Deal entity
          if (customTabView.getCustomSection().getSectionName().equals("Overview") &&
              customTabView.getCustomSection().getCustomFormModule().getModuleName().equals(CustomFormModulesEnum.DEAL)) {
            dealOpportunityListenerService.updateDealsOpportunity((Deal) entity);
          }

        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
          logger.error("An error occurred", e); // Handle the exception appropriately
        }

        // Update the DTO with the saved SubmittedForm
        customTabViewValuesDto.setSubmittedForm(submittedFormMapper.submittedFormToSubmittedFormDto(submittedForm));
        return customTabViewValuesDto;
      }
    }
    return null;
  }


  @Override
  @Transactional
  public CustomFormDto manageCustomForm(CustomFormDto customFormDto) {
    Date newDate = new Date();

    //SAVING CUSTOM-FORM
    CustomForm newCustomForm = customFormMapper.customFormDtoToCustomForm(customFormDto);

    if (customFormDto.getId() == null) {
      newCustomForm.setCreatedAt(newDate);
    }
    newCustomForm.setUpdatedAt(newDate);
    newCustomForm = formRepository.save(newCustomForm);

    //SAVING CUSTOM-FORM'S FIELD-SETS
    CustomFieldset newFieldset;
    for (CustomFieldSetDto fieldSetDto : customFormDto.getFieldSets()) {
      CustomFieldset customFieldSet = customFieldSetMapper.customFieldSetDtoToCustomFieldSet(
          fieldSetDto);
      customFieldSet.setCustomForm(newCustomForm);
      newFieldset = fieldSetRepository.save(customFieldSet);

      //SAVING FIELD-SET'S FIELDS
      CustomField newField;
      for (CustomFieldDto fieldDto : fieldSetDto.getFields()) {
        CustomField field = customFieldMapper.customFieldDtoToCustomField(fieldDto);

        field.setParentFieldSet(customFieldSet);
        newField = fieldRepository.save(field);

        newFieldset.getFields().add(newField);
      }

      boolean isRelatedToDealOverviewFieldSets = formRepository.isRelatedToDealOverviewFieldSets(newCustomForm.getId());
      //SAVING OVERVIEW-FIELDS IF MODULE-SCOPE IS RELATED TO A DEAL OVERVIEW FIELDSET
      if (isRelatedToDealOverviewFieldSets) {
        dealFormBuilderService.saveRelatedOverviewFields(newFieldset.getFields(), newCustomForm.getEntityScope(),
            OverviewFieldRelatedEntityEnum.DEAL);
      }
      boolean isRelatedToCompanyOverviewFieldSets = formRepository.isRelatedToCompanyOverviewFieldSets(newCustomForm.getId());

      if (isRelatedToCompanyOverviewFieldSets) {
        dealFormBuilderService.saveRelatedOverviewFields(newFieldset.getFields(), newCustomForm.getEntityScope(),
            OverviewFieldRelatedEntityEnum.COMPANY);
      }

      if (!newCustomForm.getFieldSets().contains(newFieldset)) {
        newCustomForm.getFieldSets().add(newFieldset);
      }
    }

    CustomForm savedForm = formRepository.save(newCustomForm);

    optionRepository.deleteAllByIdInBatch(customFormDto.getDeletedOptionsIds());
    //this.deleteSubFields(customFormDto.getDeletedSubFields());
    this.deleteCustomFields(customFormDto.getDeletedFieldsIds(), false);
    this.deleteCustomFieldsets(customFormDto.getDeletedFieldsetsIds());

    complianceEntityCustomFieldService.saveCustomFormAsComplianceEntityCustomFields(savedForm);
    return customFormMapper.customFormToCustomFormDto(savedForm);
  }

  @Transactional
  public void deleteCustomFieldsets(List<Long> fieldsetsToDelete) {
    fieldsetsToDelete.forEach(id -> fieldSetRepository.deleteById(id));
  }

  @Transactional
  public void deleteCustomFields(List<Long> fieldsToDelete, boolean isParentDeleted) {
    // First, delete compliance entity custom fields
    complianceEntityCustomFieldService.deleteComplianceEntityCustomFieldsByCustomFieldId(fieldsToDelete);

    // Retrieve the custom fields and their related entities in one go
    List<CustomField> customFields = fieldRepository.findAllById(fieldsToDelete);

    // Collect all subfield IDs
    Set<Long> allFieldIdsToDelete = new HashSet<>(fieldsToDelete);
    customFields.forEach(customField ->
        allFieldIdsToDelete.addAll(customField.getSubFields().stream()
            .map(CustomField::getId)
            .collect(Collectors.toSet())));

    // Map the related entities, filtering out nulls in the process
    List<EnvironmentOverviewFields> environmentOverviewFields = customFields.stream()
        .map(CustomField::getRelatedEnvironmentOverviewField)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());

    Set<Long> options = customFields.stream()
        .flatMap(customField -> customField.getOptions().stream())
        .filter(Objects::nonNull)
        .map(FieldOption::getId)
        .collect(Collectors.toSet());

    List<VisibilityConfiguration> visibilityConfigurations = customFields.stream()
        .map(CustomField::getVisibilityConfiguration)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());

    List<OverviewFields> overviewFields = customFields.stream()
        .map(CustomField::getRelatedOverviewField)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());

    // Delete associated field values
    if (!allFieldIdsToDelete.isEmpty()) {
      fieldValueRepository.deleteAllByCustomField_IdIn(allFieldIdsToDelete);
    }

    // Delete related entities if present
    if (!environmentOverviewFields.isEmpty()) {
      environmentOverviewFieldsRepository.deleteAll(environmentOverviewFields);
    }
    if (!overviewFields.isEmpty()) {
      overviewFieldsRepository.deleteAll(overviewFields);
    }
    if (!visibilityConfigurations.isEmpty()) {
      visibilityConfigurationRepository.deleteAll(visibilityConfigurations);
    }
    if (!isParentDeleted && !options.isEmpty()) {
      optionRepository.deleteAllByIdInBatch(options);
    }

    // Finally, delete the custom fields
    if (!isParentDeleted) {
      fieldRepository.deleteByIdIn(allFieldIdsToDelete);
    }
  }

  @Override
  public CustomFieldSetDto saveFieldset(SubModuleScopeEnum scope, CustomFieldSetDto fieldSetDto) {

    Optional<CustomForm> firstByEntityScope = formRepository.findFirstByEntityScope(scope);
    if (firstByEntityScope.isEmpty()) {
      return null;
    }

    CustomFieldset customFieldset = customFieldSetMapper.customFieldSetDtoToCustomFieldSet(
        fieldSetDto);

    customFieldset.setCustomForm(firstByEntityScope.get());
    CustomFieldset savedFieldset = fieldSetRepository.save(customFieldset);

    return customFieldSetMapper.customFieldsetToCustomFieldSetDto(savedFieldset);

  }

  @Override
  public boolean fieldsetExistByNameInParentForm(String fieldsetName, CustomFormDto customFormDto) {
    for (CustomFieldSetDto fieldSet : customFormDto.getFieldSets()) {
      if (fieldSet.getFieldsetName().equals(fieldsetName)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean fieldsetExistByHtmlId(String htmlId) {
    Optional<CustomFieldset> firstByFieldsetHtmlId = fieldSetRepository.findFirstByHtmlId(htmlId);
    return firstByFieldsetHtmlId.isPresent();
  }

  @Override
  public void deleteFieldById(Long fieldId) {
    this.fieldRepository.deleteById(fieldId);
  }

  @Override
  public void deleteFieldsetById(Long fieldsetId) {
    this.fieldSetRepository.deleteById(fieldsetId);
  }

  @Override
  public void deleteOptionById(List<Long> idsList) {
    this.optionRepository.deleteAllByIdInBatch(idsList);
  }

  @Override
  public List<ModuleScope> getModules() {

    List<ModuleScope> moduleScopesList = new ArrayList<>();

    for (ModuleScopeEnum parentModule : ModuleScopeEnum.values()) {

      List<SubModuleScopeEnum> subModules = Stream
          .of(SubModuleScopeEnum.values())
          .filter(subModule -> subModule.getParentModule().name().equals(parentModule.name()))
          .toList();

      moduleScopesList.add(new ModuleScope(parentModule, subModules));
    }

    return moduleScopesList;
  }

  @Override
  public List<CustomFormModuleDto> getCustomFormModules() {
    return customFormModuleMapper.customFormModuleListToCustomFormModuleDtoList(customFormModuleRepository.findAll());
  }

  @Override
  public List<CustomTabViewDto> getCustomTabViewsBySectionId(Long customSectionId) {
    CustomSection customSection = customSectionRepository.findById(customSectionId).orElse(null);
    return customSection == null ? new ArrayList<>()
        : customTabViewMapper.customTabViewListToCustomTabViewDtoList(customSection.getCustomTabViews());
  }

  @Override
  public List<CustomSectionDto> getCustomSectionsByModuleId(Long customFormModuleId) {
    CustomFormModule customFormModule = customFormModuleRepository.findById(customFormModuleId).orElse(null);

    return customFormModule == null ? new ArrayList<>()
        : customSectionMapper.customSectionListToCustomSectionDtoList(customFormModule.getCustomSections());
  }

  @Override
  public List<CustomFieldDto> getCustomFieldsByRelatedOverviewIds(List<Long> overviewIdsList) {
    List<CustomField> foundFields = fieldRepository.findByRelatedOverviewField_IdIn(
        overviewIdsList);
    return foundFields
        .stream()
        .map(field -> customFieldMapper.customFieldToCustomFieldDto(field))
        .toList();
  }

  @Override
  public CustomFormDto filterCustomFormByCheckedMandatoryOverviewIds(List<Long> overviewIdsList,
      SubModuleScopeEnum scope) {
    CustomForm form = formRepository.findFirstByEntityScope(scope).orElse(null);
    try {
      if (form == null) {
        throw new NotFoundException("Form with scope: " + scope + " not found!");
      }
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }

    CustomForm formWithVisibleFields = new CustomForm();
    formWithVisibleFields.setId(form.getId());
    formWithVisibleFields.setEntityScope(form.getEntityScope());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldset fieldsetToDisplay = new CustomFieldset();

      for (CustomField field : fieldSet.getFields()) {
        if (overviewIdsList.contains(field.getRelatedOverviewField().getId())) {
          fieldsetToDisplay.getFields().add(field);
        }
      }
      if (fieldsetToDisplay.getFields().size() > 0) {
        fieldsetToDisplay.setCustomForm(form);
        fieldsetToDisplay.setId(fieldSet.getId());
        fieldsetToDisplay.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToDisplay.setFieldsetOrder(fieldSet.getFieldsetOrder());
        fieldsetToDisplay.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToDisplay.setHtmlId(fieldSet.getHtmlId());
        formWithVisibleFields.getFieldSets().add(fieldsetToDisplay);
      }
    }

    return customFormMapper.customFormToCustomFormDto(formWithVisibleFields);
  }

  @Override
  public CustomFormDto filterCustomFormByVisibleOverviews(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      SubModuleScopeEnum scope,
      Long entityId
  ) {
    CustomForm form = formRepository.findFirstByEntityScope(scope).orElse(null);
    try {
      if (form == null) {
        throw new NotFoundException("Form with scope: " + scope + " not found!");
      }
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }

    Map<Long, FieldConfigurationShortcutDto> statusConfig = new HashMap<>();
    overviewsConfigs.forEach(overview -> statusConfig.put(overview.getOverviewId(), overview));

    CustomForm formWithVisibleFields = new CustomForm();
    formWithVisibleFields.setId(form.getId());
    formWithVisibleFields.setEntityScope(form.getEntityScope());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldset fieldsetToDisplay = new CustomFieldset();

      for (CustomField field : fieldSet.getFields()) {
        if (statusConfig.get(field.getRelatedOverviewField().getId()) != null &&
            statusConfig.get(field.getRelatedOverviewField().getId()).isDisplayed()) {
          fieldsetToDisplay.getFields().add(field);
        }
      }
      if (fieldsetToDisplay.getFields().size() > 0) {
        fieldsetToDisplay.setCustomForm(form);
        fieldsetToDisplay.setId(fieldSet.getId());
        fieldsetToDisplay.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToDisplay.setFieldsetOrder(fieldSet.getFieldsetOrder());
        fieldsetToDisplay.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToDisplay.setHtmlId(fieldSet.getHtmlId());
        formWithVisibleFields.getFieldSets().add(fieldsetToDisplay);
      }
    }
    CustomFormDto customFormDto = customFormMapper.customFormToCustomFormDto(formWithVisibleFields);
    customFormDto.setCustomFormVisibilityMap(
        formBuilderVisibilityService.getCustomFormVisibilityMapDto(formWithVisibleFields, entityId));

    return customFormDto;
  }

  @Override
  public CustomFormDto filterCustomFormByVisibleOverviewsAndCustomTabViewId(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      Long customTabViewId,
      Long entityId
  ) {
    CustomForm form = formRepository.findByCustomTabViewId(customTabViewId);
    try {
      if (form == null) {
        throw new NotFoundException("Form with tabViewId: " + customTabViewId + " not found!");
      }
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }

    Map<Long, FieldConfigurationShortcutDto> statusConfig = new HashMap<>();
    overviewsConfigs.forEach(overview -> statusConfig.put(overview.getOverviewId(), overview));

    CustomForm formWithVisibleFields = new CustomForm();
    formWithVisibleFields.setId(form.getId());
    formWithVisibleFields.setEntityScope(form.getEntityScope());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldset fieldsetToDisplay = new CustomFieldset();

      for (CustomField field : fieldSet.getFields()) {
        if (statusConfig.get(field.getRelatedOverviewField().getId()) != null &&
            statusConfig.get(field.getRelatedOverviewField().getId()).isDisplayed()) {
          fieldsetToDisplay.getFields().add(field);
        }
      }
      if (fieldsetToDisplay.getFields().size() > 0) {
        fieldsetToDisplay.setCustomForm(form);
        fieldsetToDisplay.setId(fieldSet.getId());
        fieldsetToDisplay.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToDisplay.setFieldsetOrder(fieldSet.getFieldsetOrder());
        fieldsetToDisplay.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToDisplay.setHtmlId(fieldSet.getHtmlId());
        formWithVisibleFields.getFieldSets().add(fieldsetToDisplay);
      }
    }
    CustomFormDto customFormDto = customFormMapper.customFormToCustomFormDto(formWithVisibleFields);
    customFormDto.setCustomFormVisibilityMap(
        formBuilderVisibilityService.getCustomFormVisibilityMapDto(formWithVisibleFields, entityId));

    return customFormDto;
  }

  @Override
  public CustomFormDto filterCustomFormByVisibleAboutCompany(
      List<FieldConfigurationShortcutDto> overviewsConfigs,
      SubModuleScopeEnum scope,
      Long entityId
  ) {
    CustomForm form = formRepository.findFirstByEntityScope(scope).orElse(null);
    try {
      if (form == null) {
        throw new NotFoundException("Form with scope: " + scope + " not found!");
      }
    } catch (NotFoundException e) {
      throw new RuntimeException(e);
    }

    Map<Long, FieldConfigurationShortcutDto> envConfig = new HashMap<>();
    overviewsConfigs.forEach(overview -> envConfig.put(overview.getOverviewId(), overview));

    CustomForm formWithVisibleFields = new CustomForm();
    formWithVisibleFields.setId(form.getId());
    formWithVisibleFields.setEntityScope(form.getEntityScope());

    for (CustomFieldset fieldSet : form.getFieldSets()) {
      CustomFieldset fieldsetToDisplay = new CustomFieldset();

      for (CustomField field : fieldSet.getFields()) {
        if (envConfig.get(field.getRelatedEnvironmentOverviewField().getId()) != null &&
            envConfig.get(field.getRelatedEnvironmentOverviewField().getId()).isDisplayed()) {
          fieldsetToDisplay.getFields().add(field);
        }
      }
      if (fieldsetToDisplay.getFields().size() > 0) {
        fieldsetToDisplay.setCustomForm(form);
        fieldsetToDisplay.setId(fieldSet.getId());
        fieldsetToDisplay.setFieldsetName(fieldSet.getFieldsetName());
        fieldsetToDisplay.setFieldsetOrder(fieldSet.getFieldsetOrder());
        fieldsetToDisplay.setStaticFieldset(fieldSet.isStaticFieldset());
        fieldsetToDisplay.setHtmlId(fieldSet.getHtmlId());
        formWithVisibleFields.getFieldSets().add(fieldsetToDisplay);
      }
    }
    if (entityId >= 0) {
      formBuilderVisibilityService.applyRuleVisibilityFilter(formWithVisibleFields, entityId);
    }
    CustomFormDto customFormDto = customFormMapper.customFormToCustomFormDto(formWithVisibleFields);
    return customFormDto;
  }

  @Override
  @Transactional
  public List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameList(CustomFormModulesEnum customFormModule,
      List<String> sectionNameList) {
    return getCustomFieldDto(formRepository.findByParentModuleAndSectionNameIn(sectionNameList, customFormModule));
  }

  @Override
  public List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameAndTabViewName(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName) {
    return getCustomFieldDto(
        formRepository.findByParentModuleAndSectionNameAndTabViewName(customFormModule, customSectionName, customTabViewName));
  }

  public List<CustomFieldDto> getCustomFieldDto(List<CustomForm> customForms) {
    return customForms.stream()
        .flatMap(customForm -> customForm.getFieldSets().stream())
        .flatMap(customFieldSet -> customFieldSet.getFields().stream())
        .map(customFieldMapper::customFieldToCustomFieldDto)
        .toList();
  }


  @Override
  public List<CustomFieldDto> getCustomFieldsByDealProfileTabAndDynamicTabs() {
    return getCustomFieldDto(formRepository.findByParentModuleAndSectionNameOrEntityScope("Overview", CustomFormModulesEnum.DEAL,
        SubModuleScopeEnum.DEAL_OVERVIEW));
  }

}


