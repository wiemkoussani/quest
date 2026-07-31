package com.africinvest.migration.partitions.bloc101;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.migration.SpringUtility;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class V1_466_0__initCustomFieldsRelatedDocumentsSource extends BaseJavaMigration {

  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);
  private final ActivityRepository activityRepository = SpringUtility.getBean(ActivityRepository.class);
  private final ContactRepository contactRepository = SpringUtility.getBean(ContactRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);
  private final SubmittedFormRepository submittedFormRepository = SpringUtility.getBean(SubmittedFormRepository.class);
  private final IDocumentService documentService = SpringUtility.getBean(IDocumentService.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<SubmittedForm> submittedForms = submittedFormRepository.findAll();
    this.setDocumentsSources(submittedForms);
  }

  private void setDocumentsSources(List<SubmittedForm> submittedForms) {
    final List<String> dealRelatedModulesNames = Arrays.asList("ESG", "STAKEHOLDER", "SHAREHOLDER", "COMMITTEE_MEMBER", "LOAN"
    );
    for (SubmittedForm submittedForm : submittedForms) {
      for (CustomFieldValue customFieldValue : submittedForm.getCustomFieldValues()) {
        CustomField customField = customFieldValue.getCustomField();
        String moduleName = null;
        String sectionName = null;
        if (customField != null) {
          CustomSection customSection = customField.getParentFieldSet().getCustomForm().getCustomTabView().getCustomSection();
          moduleName = dealRelatedModulesNames.contains(customSection.getCustomFormModule().getModuleName().name())
              ? CustomFormModulesEnum.DEAL.name()
              : customSection.getCustomFormModule().getModuleName().name();
          sectionName = customSection.getSectionName();
        }
        List<SingularValue> values = customFieldValue.getValues();
        if (customField != null && customField.getFieldType() != null && customField.getFieldType() == CustomFieldTypeEnum.file
            && !values.isEmpty()) {
          for (SingularValue singularValue : values) {
            String jsonString = singularValue.getValue();
            if (jsonString != null && !jsonString.isEmpty()) {
              List<Long> documentIds = this.extractDocumentIds(jsonString);
              for (Long id : documentIds) {
                this.processDocument(id, moduleName, sectionName);
              }
            }
          }
        }
      }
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
      Logger logger = LoggerFactory.getLogger(this.getClass());
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

}
