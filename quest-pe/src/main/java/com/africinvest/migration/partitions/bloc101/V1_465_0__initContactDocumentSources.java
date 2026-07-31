package com.africinvest.migration.partitions.bloc101;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.enumerations.DocumentLinkedToEnum;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.specification.ActivitySpecification;
import com.africinvest.erp.service.edm.IEdmSpecificationProvider;
import com.africinvest.migration.SpringUtility;
import java.util.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

public class V1_465_0__initContactDocumentSources extends BaseJavaMigration {

  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);
  private final ActivityRepository activityRepository = SpringUtility.getBean(ActivityRepository.class);
  private final ContactRepository contactRepository = SpringUtility.getBean(ContactRepository.class);
  private final DocumentRepository documentRepository = SpringUtility.getBean(DocumentRepository.class);
  private final IEdmSpecificationProvider edmSpecificationProvider = SpringUtility.getBean(IEdmSpecificationProvider.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<Long> contactsIds = contactRepository.findAllContactIds();
    List<Activity> contactActivities = this.findActivitiesByExtParticipantsFromRepository(contactsIds);
    List<Document> activitiesDocuments = contactActivities.stream().map(Activity::getDocuments).flatMap(Collection::stream).toList();
    DocumentSource activitiesDocumentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("CONTACT",
        "CONTACTS.CONTACTS_ITEMS.ACTIVITIES");
    activitiesDocuments.forEach(document -> {
      document.setDocumentSource(activitiesDocumentSource);
    });

    DocumentSource contactKycDocumentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("CONTACT",
        "CONTACTS.CONTACTS_ITEMS.KYC");
    List<Document> contactKycDocuments = documentRepository.findAllContactKycDocuments();
    contactKycDocuments.forEach(document -> {
      document.setDocumentSource(contactKycDocumentSource);
    });

    List<Document> contactDocuments = this.findAllContactDocuments(contactsIds);
    DocumentSource contactDocumentSource = documentSourceRepository.findDocumentSourceByModuleNameAndSectionName("CONTACT",
        "CONTACTS.CONTACTS_ITEMS.DOCUMENTS");
    contactDocuments.forEach(document -> {
      document.setDocumentSource(contactDocumentSource);
    });
  }

  public List<Activity> findActivitiesByExtParticipantsFromRepository(List<Long> extParticipants) {

    SpecificationConfig specificationConfig = new SpecificationConfig();
    ActivitySpecification activitySpecification = this.getActivitySpecification(extParticipants);
    Specification<Activity> specification = Specification.where(new EntitySpecification<>(activitySpecification, specificationConfig));
    return activityRepository.findAll(specification);

  }

  private ActivitySpecification getActivitySpecification(List<Long> extParticipant) {
    Set<Long> relatedOrExtParticipantsIds = new HashSet<>();
    relatedOrExtParticipantsIds.addAll(extParticipant);
    return new ActivitySpecification("", null, null, new ArrayList<>(), new ArrayList<>(), relatedOrExtParticipantsIds);

  }

  public List<Document> findAllContactDocuments(List<Long> contactIds) {
    DocumentsFilterDto filter = new DocumentsFilterDto();
    filter.setEntityIds(contactIds);
    filter.setLinkedToEnums(List.of(DocumentLinkedToEnum.CONTACT));
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), specificationConfig));
    List<Document> documents = documentRepository.findAll(specification);
    return documents;
  }
}
