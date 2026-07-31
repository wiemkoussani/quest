package com.africinvest.erp.service.impl.edm;

import static com.africinvest.utils.constants.DocumentModuleSectionConstants.CROSS_MODULE_SECTION_MAPPING;
import static com.africinvest.utils.constants.DocumentModuleSectionConstants.SHARED_SECTIONS;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.FundDocumentMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SingularValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.task.UpdateTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.*;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.UpdateTaskTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.company.CapitalizationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsValuesRepository;
import com.africinvest.erp.repository.parameter.EdmCategoryRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.task.UpdateTaskRepository;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.edm.IEdmSpecificationProvider;
import com.africinvest.erp.service.impl.document.DocumentsUtilsService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.DocumentModuleSectionConstants;
import com.africinvest.utils.constants.DocumentSections;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.xhtmlrenderer.pdf.ITextRenderer;

@Slf4j
@Service
@RequiredArgsConstructor
public class EdmServiceImpl implements IEdmService {

  private static final String UPLOAD_COMPONENT_PREFIX = "UploadFileInputComponent";

  private static final List<String> DEAL_PROFILE_SUB_SECTIONS = List.of(DocumentSections.Deal.DOCUMENTS, DocumentSections.Deal.STAKEHOLDERS,
      DocumentSections.Deal.ACTIVITIES_AND_MEETINGS, DocumentSections.Deal.SHAREHOLDERS_AND_GOVERNANCE);
  private static final List<String> DEAL_ESG_SUB_SECTIONS = List.of(DocumentSections.Deal.ESGFIRSTTAP, DocumentSections.Deal.IMPACT_DATA,
      DocumentSections.Deal.ESG_DOCUMENTS);
  private static final List<String> FUND_PROFILE_SUB_SECTIONS = List.of(DocumentSections.Fund.MEETINGS, DocumentSections.Fund.FUNDRAISING,
      DocumentSections.Fund.EVENT);
  private static final List<String> FUND_MANAGEMENT_SUB_SECTIONS = List.of(
      DocumentSections.Fund.CASHFLOWS);
  private static final List<String> COMPANY_PROFILE_SUB_SECTIONS = List.of(DocumentSections.Company.DOCUMENTS,
      DocumentSections.Company.ACTIVITIES_AND_MEETINGS);
  private static final List<String> INVESTOR_PROFILE_SUB_SECTIONS = List.of(DocumentSections.Investor.KYC_DOCUMENTS,
      DocumentSections.Investor.MAIN, DocumentSections.Investor.KYC);
  private static final List<String> VEHICLE_PROFILE_SUB_SECTIONS = List.of(DocumentSections.Investor.KYC_DOCUMENTS,
      DocumentSections.Investor.MAIN, DocumentSections.Investor.KYC);

  private static Comparator<EdmCategory> folderComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final UpdateTaskRepository updateTaskRepository;
  private final FundRepository fundRepository;
  private final CompanyRepository companyRepository;
  private final ContactRepository contactRepository;
  private final MissionRequestRepository missionRequestRepository;
  private final MissionRepository missionRepository;
  private final EdmCategoryRepository edmCategoryRepository;
  private final DealRepository dealRepository;
  private final FundDocumentMapper fundDocumentMapper;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final AuditUtils auditUtils;
  private final DocumentMapper documentMapper;
  private final DocumentsUtilsService documentsUtilsService;
  private final GrantRepository grantRepository;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  @Lazy
  private final IContactService contactService;
  private final CapitalizationRepository capitalizationRepository;
  private final IUnlockRequestRepository iUnlockRequestRepository;
  @Lazy
  private final IDocumentService documentService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IEdmSpecificationProvider edmSpecificationProvider;
  private final DocumentSourceRepository documentSourceRepository;
  private final ActivityRepository activityRepository;
  private final SubmittedFormRepository submittedFormRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final InvestorRepository investorRepository;
  private final DocumentDeleteCleaner documentDeleteCleaner;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final CashflowFieldsValuesRepository cashflowFieldsValuesRepository;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  private <T> java.util.function.Predicate<T> distinctByKey(java.util.function.Function<? super T, Object> keyExtractor) {
    java.util.Map<Object, Boolean> seen = new java.util.HashMap<>();
    return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
  }

  @Override
  public void removeDocument(Long documentId) throws DocumentNotFoundException {
    Document document = documentRepository.findById(documentId).orElse(null);
    if (document == null) {
      throw new DocumentNotFoundException();
    } else {
      if (document.getAfricinvestEntity() != null) {
        activateEntityAudit(document.getAfricinvestEntity());
      } else if (document.getCompany() != null) {
        auditUtils.activateDealAudit(document.getCompany());
      }
      List<UpdateTask> updateTaskList;
      updateTaskList = updateTaskRepository.findActiveByDocument(documentId);
      if (updateTaskList != null) {
        for (UpdateTask task : updateTaskList) {
          task.setActive(false);
        }
      }
      List<DocumentDto> versions = documentService.getDocumentVersionList(documentId);

      if (versions != null) {

        for (DocumentDto version : versions) {
          this.removeDocument(version.getId());
        }
      }
      removeDocumentFromCapitalization(documentId);
      documentDeleteCleaner.cleanupForeignKeyReferences(documentId);
      documentRepository.deleteById(documentId);

    }
  }


  public void removeDocumentFromCapitalization(Long documentId) {
    List<Capitalization> capitalizations = capitalizationRepository.findCapitalizationsByDocumentsId(documentId);
    capitalizations.forEach((capitalization) -> capitalization.getDocuments().removeIf(document -> document.getId() == documentId));
    capitalizationRepository.saveAll(capitalizations);
  }


  public DocumentDto saveDocument(DocumentDto docDto, boolean isEsgDocument, Long dealId, boolean isVersion) {
    Document document = new Document();
    return this.saveDocumentData(document, docDto, isEsgDocument, dealId, isVersion);
  }

  @Override
  @Transactional
  public DocumentDto updateDocument(DocumentDto docDto, boolean isEsgDocument, Long dealId, boolean isVersion) {
    Document document = documentRepository.findById(docDto.getId()).orElse(null);
    if (document == null) {
      throw new EntityNotFoundException("Document not found with id: " + docDto.getId());
    }
    return this.saveDocumentData(document, docDto, isEsgDocument, dealId, isVersion);
  }

  //Saves Document (and updates company or deal) logic to be changed to be more general
  private DocumentDto saveDocumentData(Document document, DocumentDto docDto, boolean isEsgDocument, Long dealId, boolean isVersion) {
    Company company = null;
    // Set company (Deal)
    if (docDto.getAfricInvestEntityDto() != null) {
      company = companyRepository.findById(docDto.getAfricInvestEntityDto().getId()).orElse(null);
      if (company != null) {
        auditUtils.activateDealAudit(company);
        company.setAuditField(!company.getAuditField());
        if (isEsgDocument) {
          document.setEsgCompany(company);
        } else {
          document.setCompany(company);
        }
      }
    }
    // Update deal audit
    Deal deal = null;
    if (dealId != null) {
      deal = dealRepository.findById(dealId).orElse(null);
      if (deal != null) {
        deal.setAuditField(!deal.isAuditField());
        document.setDeal(deal);
      }
    }

    if (isVersion) {
      document.setName(docDto.getName());
    }

    document = this.updateDocumentData(document, docDto);

    // Save the Document
    document = documentRepository.save(document);

    // Access Control Logic
    if (dealId != null) {
      document = manageDocumentAccessRights(document, docDto, isEsgDocument, dealId, company);
    }
    return documentMapper.documentToDocumentDto(document);
  }

  @Override
  public Document updateDocumentData(Document document, DocumentDto docDto) {
    // Common Fields
    document.setTaskIsSent(false);
    document.setDescription(docDto.getDescription());

    if (docDto.getRelatedTo() != null) {
      documentsUtilsService.setDocumentRelatedToField(docDto, new Document[]{document});
    }

    document.setYear(docDto.getYear());
    if (docDto.getCategories() != null && !docDto.getCategories().isEmpty()) {
      document.setCategories(fundDocumentMapper.edmCategoryDtoToEdmCategory(docDto.getCategories()));
    } else {
      document.setCategories(null);
    }

    // Expiration and Notification Logic
    setTaskData(document, docDto);

    if (docDto.getExpireDate() != null) {
      document.setExpireDate(docDto.getExpireDate());
    }
    if (docDto.getNotifyMe() != null) {
      document.setNotifyMe(docDto.getNotifyMe());
    }

    if (docDto.getDays() != null) {
      document.setDays(docDto.getDays());
    }
    if (docDto.getWeeks() != null) {
      document.setWeeks(docDto.getWeeks());
    }
    if (docDto.getYears() != null) {
      document.setYears(docDto.getYears());
    }
    if (docDto.getMonths() != null) {
      document.setMonths(docDto.getMonths());
    }
    if (docDto.getSummary() != null) {
      document.setSummary(docDto.getSummary());
    }
    document.setDocumentName(docDto.getDocumentName());
    document.setDocumentSource(documentMapper.documentSourceDtoToDocumentSource(docDto.getDocumentSource()));
    return document;
  }

  public void setTaskData(Document document, DocumentDto docDto) {
    if (docDto.getExpireDate() != null && document.getExpireDate() != null) {
      boolean sameExpireDate = documentsUtilsService.toLocalDate(docDto.getExpireDate())
          .isEqual(documentsUtilsService.toLocalDate(document.getExpireDate()));
      if (docDto.getNotifyMe() != null) {
        if (docDto.getNotifyMe().equals(document.getNotifyMe()) && sameExpireDate) {
          document.setTaskIsSent(true);
        }
      } else if (document.getNotifyMe() == null && sameExpireDate) {
        document.setTaskIsSent(true);
      }
    }
    if (docDto.getExpireDate() != null && (docDto.getMonths() != null || docDto.getYears() != null
        || docDto.getWeeks() != null || docDto.getDays() != null)) {
      document.setTaskIsSent(false);
      document.setNextSent(documentsUtilsService.setNextSent(documentMapper.documentDtoToDocument(docDto)));
    }
  }

  public Document manageDocumentAccessRights(Document document, DocumentDto docDto, boolean isEsgDocument, Long dealId, Company company) {
    List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByDealId(dealId);
    FundDocumentAccessConfig fundDocumentAccessConfig = !fundDocumentAccessConfigList.isEmpty()
        ? fundDocumentAccessConfigList.get(0) : null;

    if (docDto.getCategories() != null && !docDto.getCategories().isEmpty()) {
      List<Document> documents = isEsgDocument
          ? documentRepository.findByEsgCompany(company)
          : documentRepository.findByCompany(company);

      if (fundDocumentAccessConfig != null) {
        documentsUtilsService.saveDocumentConfig(new Document[]{document}, fundDocumentAccessConfig);
      } else {
        documents.forEach(d -> {
          List<AIUser> users = new ArrayList<>();
          users.add(d.getOwner());
          d.setAuthorizedUsers(users);
        });
        documentRepository.saveAll(documents);
      }
    } else {
      document.setAuthorizedRoles(
          fundDocumentAccessConfig != null ? new ArrayList<>(fundDocumentAccessConfig.getAuthRoles()) : new ArrayList<>());
      document.setBlackListedUsers(
          fundDocumentAccessConfig != null ? new ArrayList<>(fundDocumentAccessConfig.getBlackList()) : new ArrayList<>());
      document.getAuthorizedUsers()
          .addAll(fundDocumentAccessConfig != null ? new ArrayList<>(fundDocumentAccessConfig.getWhiteList()) : new ArrayList<>());
      document = documentRepository.save(document);
    }
    return document;
  }


  @Override
  @Transactional
  public void saveContactDocument(Long contactId, Long documentId) throws ContactNotFoundException {
    Document document = documentRepository.findById(documentId).orElse(null);
    Contact contact = contactRepository.findById(contactId).orElse(null);

    if (contact != null) {
      contact.getDocuments().add(document);
      document.setContact(contact);
      documentService.removeStagingTagFromDocumentNoSave(document);
    } else {
      throw new ContactNotFoundException();
    }
    documentRepository.save(document);
    contactRepository.save(contact);
  }

  @Override
  @Transactional
  public void saveFundDocument(Long fundId, Long documentId) {
    Document document = documentRepository.findById(documentId).orElse(null);
    Fund fund = fundRepository.findById(fundId).orElse(null);

    if (fund != null) {
      document.setAfricinvestEntity(fund);
      documentService.removeStagingTagFromDocumentNoSave(document);
    }
    documentRepository.save(document);
  }

  @Override
  @Transactional
  public void saveMissionRequestDocument(Long requestId, Long documentId) {
    Document document = documentRepository.findById(documentId).orElse(null);
    MissionRequest request = missionRequestRepository.findById(requestId).orElse(null);
    if (request != null) {
      request.getDocuments().add(document);
      document.setRequest(request);
      documentService.removeStagingTagFromDocumentNoSave(document);
    }
    documentRepository.save(document);
    missionRequestRepository.save(request);

  }

  @Override
  @Transactional
  public void saveMissionDocument(Long missionId, Long documentId) {
    Document document = documentRepository.findById(documentId).orElse(null);
    Mission mission = missionRepository.findById(missionId).orElse(null);
    if (mission != null) {
      mission.getDocuments().add(document);
      document.setMissionDoc(mission);
      documentService.removeStagingTagFromDocumentNoSave(document);
    }
    documentRepository.save(document);
    missionRepository.save(mission);
  }

  @Override
  @Transactional
  public void saveGrantRequestDocument(Long grantId, Long documentId, String status) {
    Document document = documentRepository.findById(documentId).orElse(null);
    FtiGrant grant = grantRepository.findFtiGrantById(grantId);
    if (grant != null) {
      documentService.removeStagingTagFromDocument(document);
      if (status.equals("FIRST_UNLOCK_REQUEST")) {
        document.setFtiGrantStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
      } else if (status.equals("SECOND_UNLOCK_REQUEST")) {
        document.setFtiGrantStatus(GrantStatusEnum.SECOND_UNLOCK_REQUEST);
      }
      grant.getDocuments().add(document);
    }
  }

  @Override
  @Transactional
  public void saveGrantRequestDocuments(Long grantId, List<Long> documentIds, String status) {
    FtiGrant grant = grantRepository.findFtiGrantById(grantId);
    List<Document> documentList = documentRepository.findByIdIn(documentIds);
    for (Document document : documentList) {
      if (grant != null) {
        documentService.removeStagingTagFromDocument(document);
        if (status.equals("FIRST_UNLOCK_REQUEST")) {
          document.setFtiGrantStatus(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
        } else if (status.equals("SECOND_UNLOCK_REQUEST")) {
          document.setFtiGrantStatus(GrantStatusEnum.SECOND_UNLOCK_REQUEST);
        }
        grant.getDocuments().add(document);
      }
    }
  }


  @Override
  public List<Long> getAccessibleDocumentIds(){

    List<Document> documents = getAccessibleDocuments();

    List<Long> ids = new ArrayList<>();
    for (Document doc : documents) {
      if (doc.getId() != null) {
        ids.add(doc.getId());
      }
    }
    return ids;
  }

  private List<Document> getAccessibleDocuments(){
    //create specification config
    SpecificationConfig specificationConfig = new SpecificationConfig("docDate", "ASC",
            "", "");
    // get all document sources
    List<Long> documentSources = geAllDocumentsSources().stream().map(DocumentSourceDto::getId).toList();

    List<Document> documents = new ArrayList<>();
    try {
    for(Long i : documentSources){

        DocumentsFilterDto newFilter = new DocumentsFilterDto();
        newFilter.setDocumentSources(List.of(i));
        Specification<Document> specification = buildDocumentSpecification(newFilter, specificationConfig);

        documents.addAll(documentRepository.findAll(specification)
                .stream()
                .filter(document -> document.getAiStatus()!= AiStatus.ERROR)
                .toList());

    }
    } catch (Exception e) {
      log.error("Error fetching documents for source ", e);
    }

   return documents;
  }

  /**
   * Retrieves a paginated list of documents for a single document source.
   * Applies filter criteria and access rights, then maps results to DTOs.
   */
  @Override
  @Transactional
  public ResultListWrapper<DocumentDto> getDocumentPage(DocumentsFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig) {
    Specification<Document> specification = buildDocumentSpecification(filter, specificationConfig);

    List<DocumentDto> result =documentRepository.findAll(specification, page)
            .stream()
            .map(documentMapper::documentToDocumentDto)
            .toList();

    Long count = documentRepository.count(specification);
    return new ResultListWrapper<>(count, result);
  }
  @Transactional
  @Override
  public ResultListWrapper<DocumentDto> getDocumentPageByStatusNotError(DocumentsFilterDto filter, PageRequest page,
                                                                        SpecificationConfig specificationConfig) {
    Specification<Document> specification = buildDocumentSpecification(filter, specificationConfig);

    List<DocumentDto> result =documentRepository.findAll(specification, page)
            .stream()
            .filter(document -> document.getAiStatus()!= AiStatus.ERROR)
            .map(documentMapper::documentToDocumentDto)
            .toList();

    Long count = (long) result.size();
    return new ResultListWrapper<>(count, result);
  }

  /**
   * Builds the full document specification based on the filter and access rights.
   */
  private Specification<Document> buildDocumentSpecification(DocumentsFilterDto filter,
                                                             SpecificationConfig specificationConfig) {
    setSearchFields(specificationConfig);

    Specification<Document> specification = buildBaseSpecification(filter, specificationConfig);

    if (hasDocumentSources(filter)) {
      specification = specification.and(buildAccessRightsSpecification(filter));
    } else {
      specification = buildFallbackSpecification(filter, specification, specificationConfig);
    }

    return specification;
  }

  /**
   * Sets the searchable fields in the specification configuration.
   */
  private void setSearchFields(SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
            Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
  }

  /**
   * Builds the base specification for documents using the EDM specification provider.
   */
  private Specification<Document> buildBaseSpecification(DocumentsFilterDto filter, SpecificationConfig config) {
    return Specification.where(new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), config));
  }
  /**
   * Checks if the filter contains any document sources.
   */
  private boolean hasDocumentSources(DocumentsFilterDto filter) {
    return filter != null && filter.getDocumentSources() != null && !filter.getDocumentSources().isEmpty();
  }
  /**
   * Builds the access rights specification for documents based on the filter.
   */
  private Specification<Document> buildAccessRightsSpecification(DocumentsFilterDto filter) {
    return accessRightsSpecificationService.getDocumentSpecification(filter);
  }

  /**
   * Builds specification for fallback filters: categories, years, or linked enums.
   */
  private Specification<Document> buildFallbackSpecification(DocumentsFilterDto filter,
                                                             Specification<Document> baseSpec,
                                                             SpecificationConfig config) {
    if (hasCategories(filter)) {
      return this.getAccessibleDocumentsSpecificationGroupedByCategory(filter, baseSpec);
    } else if (hasYears(filter)) {
      return this.getAccessibleDocumentsSpecificationGroupedByYear(filter, baseSpec);
    } else if (hasLinkedToEnums(filter)) {
      return buildLinkedEnumsSpecification(filter, config, baseSpec);
    }
    return baseSpec;
  }
  private boolean hasCategories(DocumentsFilterDto filter) {
    return filter.getCategories() != null && !filter.getCategories().isEmpty();
  }

  private boolean hasYears(DocumentsFilterDto filter) {
    return filter.getYears() != null && !filter.getYears().isEmpty();
  }

  private boolean hasLinkedToEnums(DocumentsFilterDto filter) {
    return filter.getLinkedToEnums() != null && !filter.getLinkedToEnums().isEmpty();
  }
  /**
   * Builds specification for multiple linked-to enums.
   * Keeps the same logic as original: for each document source, build spec + access rights, then combine with OR.
   */
  private Specification<Document> buildLinkedEnumsSpecification(DocumentsFilterDto filter,
                                                                SpecificationConfig config,
                                                                Specification<Document> baseSpec) {
    List<String> linkToAsStrings = filter.getLinkedToEnums().stream().map(Enum::name).toList();
    List<Long> documentSourcesIds = documentSourceRepository.findAllIdsByModuleNameIn(linkToAsStrings);

    Specification<Document> specification = null;

    for (Long sourceId : documentSourcesIds) {
      DocumentsFilterDto singleFilter = new DocumentsFilterDto();
      singleFilter.setDocumentSources(Collections.singletonList(sourceId));

      Specification<Document> spec = new EntitySpecification<>(
              edmSpecificationProvider.getDocumentSpecification(singleFilter), config);

      Specification<Document> accessSpec = accessRightsSpecificationService.getDocumentSpecification(singleFilter);
      Specification<Document> combined = spec.and(accessSpec);

      specification = specification == null ? Specification.where(combined) : specification.or(combined);
    }

    return specification;
  }




  public Specification<Document> getAccessibleDocumentsSpecificationGroupedByYear(DocumentsFilterDto filter,
      Specification<Document> specification) {
    Integer year = filter.getYears().get(0);
    List<Document> documents = documentRepository.findDocumentsByYear(year);
    return getAccessibleDocumentsSpecification(documents, specification);
  }

  public Specification<Document> getAccessibleDocumentsSpecificationGroupedByCategory(DocumentsFilterDto filter,
      Specification<Document> specification) {
    Long categoryId = filter.getCategories().get(0);
    List<Document> documents = documentRepository.findDocumentsByCategoryId(categoryId);
    return getAccessibleDocumentsSpecification(documents, specification);
  }

  private Specification<Document> getAccessibleDocumentsSpecification(List<Document> documents, Specification<Document> specification) {
    Set<Long> documentSourceIds = documents.stream()
        .map(doc -> doc.getDocumentSource() != null ? doc.getDocumentSource().getId() : null)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    List<Long> accessibleDocumentIds = documentSourceIds.stream()
        .flatMap(sourceId -> {
          DocumentsFilterDto tempFilter = new DocumentsFilterDto();
          tempFilter.getDocumentSources().add(sourceId);
          Specification<Document> sourceSpec = accessRightsSpecificationService.getDocumentSpecification(tempFilter);
          return documentRepository.findAll(sourceSpec).stream();
        })
        .map(Document::getId)
        .collect(Collectors.toList());

    return specification.and((root, query, cb) -> root.get("id").in(accessibleDocumentIds));
  }

  @Override
  @Transactional
  public List<Document> getDocuments(DocumentsFilterDto filter) {

    Specification<Document> specification = getDefaultDocumentSpecificationWithFilter(filter);
    List<Document> documentList = documentRepository.findAll(specification);

    return documentList;
  }

  @NotNull
  private Specification<Document> getDefaultDocumentSpecificationWithFilter(DocumentsFilterDto filter) {
    // Default values for the SpecificationConfig
    String sortField = "id";
    String order = "ASC";
    String groupByField = "";
    String searchTerm = "";
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order, groupByField, searchTerm);
    specificationConfig.setSearchFields(Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getDocumentSpecification(filter));
    return specification;
  }


  @Override
  public ResultListWrapper<DocumentDto> findByContact(Long id, Integer revisionId) {
    Contact contact = contactService.findContactFromRepository(id, revisionId);
    List<DocumentDto> dto = new ArrayList<>();
    List<Document> documents = contact.getDocuments();
    for (Document document : documents) {
      dto.add(documentMapper.documentToDocumentDto(document));
    }
    Long count = (long) dto.size();
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  public ResultListWrapper<DocumentDto> findByContactPage(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id, Integer revisionId) {
    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    if (id != null) {
      filter.getEntityIds().add(id);
    }

    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), specificationConfig));
    List<Document> documents = documentRepository.findAll(specification);
    List<DocumentDto> dto = new ArrayList<>();
    for (Document document : documents) {
      dto.add(documentMapper.documentToDocumentDto(document));
    }
    Long count = (long) dto.size();
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  public ResultListWrapper<DocumentDto> findDocumentsPageByRequest(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id) {
    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    if (id != null) {
      filter.getEntityIds().add(id);
    }
    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), specificationConfig));
    List<Document> documents = documentRepository.findAll(specification);
    List<DocumentDto> dto = new ArrayList<>();
    dto.addAll(documentMapper.documentListToDocumentDtoList(documents));
    Long count = (long) dto.size();
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  public ResultListWrapper<DocumentDto> findDocumentsPageByMission(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id) {
    specificationConfig.setSearchFields(
        Arrays.asList("name", "relatedTo.name", "year", "description", "category.name"));
    if (id != null) {
      filter.getEntityIds().add(id);
    }
    Specification<Document> specification = Specification.where(
        new EntitySpecification<>(edmSpecificationProvider.getDocumentSpecification(filter), specificationConfig));
    List<Document> documents = documentRepository.findAll(specification);
    List<DocumentDto> dto = new ArrayList<>();
    dto.addAll(documentMapper.documentListToDocumentDtoList(documents));
    Long count = (long) dto.size();
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  public ResultListWrapper<DocumentDto> findDocumentsPageByGrant(Long id) {
    FtiGrant grant = grantRepository.findFtiGrantById(id);
    Set<DocumentDto> dto = new HashSet<>();
    List<Document> distinctDocuments = grant.getDocuments().stream()
        .filter(this.distinctByKey(Document::getId))
        .toList();
    for (Document document : distinctDocuments) {
      dto.add(documentMapper.documentToDocumentDto(document));
    }
    Long count = (long) dto.size();
    return new ResultListWrapper<>(count, dto);

  }

  @Override
  public Document saveGrantOrderDocumentFromPath(Long grantId, String pdfDataAsString, String fileName, String grantType, Double rising,
      Long taskId) {
    List<UnlockRequestHistory> unlockRequestHistories = iUnlockRequestRepository.findUnlockRequestByTaskId(taskId);
    UnlockRequestHistory unlockRequestHistory = unlockRequestHistories.get(0);
    FtiGrant grant = grantRepository.findFtiGrantById(grantId);
    String documentName = "";
    if (unlockRequestHistory.getRequestedStatus() == GrantStatusEnum.FIRST_UNLOCK_REQUEST) {
      grant.setFirstSliceAmount(rising);
      documentName = "Ordre de virement Première trânche";
    } else if (unlockRequestHistory.getRequestedStatus() == GrantStatusEnum.SECOND_UNLOCK_REQUEST) {
      grant.setSecondSliceAmount(rising);
      documentName = "Ordre de virement Deuxième trânche";
    }
    ITextRenderer renderer = new ITextRenderer();
    String unescapedHtml = StringEscapeUtils.unescapeHtml4(pdfDataAsString);
    renderer.setDocumentFromString(unescapedHtml);
    renderer.layout();
    String uniqueName = documentName + "-" + grant.getProject().getCompany().getName() + "-" + grant.getBenefitGrantDecisionNumber() + "-"
        + unlockRequestHistory.getId();
    String filePath = uploadPath + uniqueName + ".pdf";
    try (OutputStream os = new FileOutputStream(filePath)) {
      Document document = documentService.createDocument(uniqueName, uniqueName + ".pdf", documentName, filePath,
          null, null, null, true, false);
      Document savedDocument = documentRepository.save(document);
      unlockRequestHistory.setGrantOrderDocument(savedDocument);
      return savedDocument;
    } catch (FileNotFoundException e) {
      logger.error("An error occurred", e);
      return null;
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return null;
    }
  }

  @jakarta.transaction.Transactional
  @Override
  public List<Document> uploadDocumentFromGrantPath(String ftiUploadPath, List<String> filesNames) throws IOException {
    StringBuilder filePath = null;
    String fileExtension = null;
    List<Document> documents = new ArrayList<>();
    for (String fileName : filesNames) {
      String uniqueName = FileUtils.generateUniqueFileName();
      filePath = new StringBuilder(uploadPath + uniqueName);
      fileExtension = "." + FilenameUtils.getExtension(fileName);
      filePath = new StringBuilder(filePath + fileExtension);
      this.copyFile(this.removeAfterLastSlash(ftiUploadPath) + fileName, filePath.toString());
      Document document = documentService.createDocument(fileName, uniqueName + fileExtension, fileName, filePath.toString(),
          null, null, null, true, false);
      documents.add(document);
    }
    return documents;
  }

  @Override
  public List<DocumentDto> findGrantOrderByRequestId(Long id) {
    Optional<UnlockRequestHistory> unlockRequestHistory = iUnlockRequestRepository.findById(id);
    List<DocumentDto> dto = new ArrayList<>();
    if (unlockRequestHistory.isPresent()) {
      Document document = unlockRequestHistory.get().getGrantOrderDocument();
      dto.add(documentMapper.documentToDocumentDto(document));
    }
    return dto;
  }

  @Transactional
  @Scheduled(cron = "${cron.documents.at.07}")
  @Scheduled(cron = "${cron.documents.at.12}")
  @Scheduled(cron = "${cron.documents.at.17}")
  public void sendUpdateDocumentTask() {
    System.out.println("Document Task");
    List<Document> documents = documentRepository.findAllPendingWithOwner();
    for (Document doc : documents) {
      AIUser user = doc.getOwner();
      trySendTask(user, doc);
    }
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void trySendTask(AIUser user, Document doc) {
    if (this.canISendTaskToUser(doc)) {
      if (!documentsUtilsService.isDocumentPeriodic(doc)) {
        doc.setTaskIsSent(true);
      }
      createUpdateTask(user, doc);
      documentRepository.save(doc);
    }
  }

  @Transactional
  public void createUpdateTask(AIUser user, Document doc) {
    UpdateTask updateTask = new UpdateTask();
    updateTask.setCreatedBy(user);
    updateTask.setActive(true);
    updateTask.setDescription(
        "This task is sent to you automatically to tell you that the file " + doc.getName()
            + " will be expired, so you can update it now ");
    updateTask.setSubject("Update document : " + doc.getName());
    updateTask.setArchived(false);
    updateTask.setSeen(false);
    updateTask.setCreationDate(new Date());
    updateTask.setRelatedDocument(doc);

    if (doc.get_Contact() != null) {
      updateTask.setRelatedTo(doc.get_Contact().getFullName());
      updateTask.setRelatedToType(UpdateTaskTypeEnum.CONTACT);
    } else if (doc.getDeal() != null) {
      updateTask.setRelatedTo(doc.getDeal().getDealName());
      updateTask.setRelatedToType(UpdateTaskTypeEnum.DEAL);
    } else if (doc.getAfricinvestEntity() != null) {
      updateTask.setRelatedTo(doc.getAfricinvestEntity().getSummary().getName());
      updateTask.setRelatedToType(UpdateTaskTypeEnum.FUND);
    } else if (doc.getCompany() != null) {
      updateTask.setRelatedTo(doc.getCompany().getName());
      updateTask.setRelatedToType(UpdateTaskTypeEnum.COMPANY);
    }

    updateTaskRepository.save(updateTask);
  }

  @Override
  @Transactional
  public List<EdmCategoryDto> saveCategories(List<EdmCategoryDto> foldersDto) {
    for (EdmCategoryDto folderDto : foldersDto) {
      EdmCategory doc = new EdmCategory();
      doc.setId(folderDto.getId());
      doc.setName(folderDto.getName());
      doc.setActive(folderDto.getActive());
      if (folderDto.getFolders().size() != 0) {
        doc.setFolders(getchildFolders(folderDto.getFolders(), doc));
      }
      doc.setSortRank(folderDto.getSortRank());
      edmCategoryRepository.save(doc);
    }
    return foldersDto;
  }

  @Override
  @Transactional
  public void deleteCategory(Long id) {
    edmCategoryRepository.setActiveFalse(id);
  }

  public void dissociateDocumentRelatedToByAESId(Long relatedToId) {
    documentRepository.findDocumentsByRelatedTo_Id(relatedToId).forEach(
        document -> document.getRelatedTo().removeIf(aes -> aes.getId().equals(relatedToId)));
  }

  private List<EdmCategory> getchildFolders(List<EdmCategoryDto> foldersDto, EdmCategory parent) {
    List<EdmCategory> folders = new ArrayList<>();
    for (EdmCategoryDto folderDto : foldersDto) {
      EdmCategory doc = new EdmCategory();
      doc.setId(folderDto.getId());
      doc.setName(folderDto.getName());
      doc.setActive(folderDto.getActive());
      doc.setParentFolder(parent);
      if (folderDto.getFolders().size() != 0) {
        doc.setFolders(getchildFolders(folderDto.getFolders(), doc));
      }
      doc.setSortRank(folderDto.getSortRank());
      folders.add(doc);
    }
    Collections.sort(folders, folderComparator);
    return folders;
  }

  private boolean canISendTaskToUser(Document document) {
    LocalDate today = LocalDate.now();
    LocalDate remindDate;
    LocalDate nextSent;
    Long numberOfDays;
    if (document.getExpireDate() != null && document.getNotifyMe() != null) {
      if (documentsUtilsService.isDocumentPeriodic(document)) {
        if (today.isEqual(documentsUtilsService.toLocalDate(document.getNextSent())) || today.isAfter(
            documentsUtilsService.toLocalDate(document.getNextSent()))) {
          document.setLastSent(document.getNextSent());
          nextSent = documentsUtilsService.toLocalDate(document.getNextSent());
          nextSent = nextSent.plusDays(documentsUtilsService.convertDateToDays(document));
          document.setNextSent(documentsUtilsService.toDate(nextSent));
          documentService.removeStagingTagFromDocument(document);
          documentRepository.save(document);
          return true;
        }
      } else {
        remindDate = this.documentsUtilsService.toLocalDate(document.getExpireDate());
        remindDate = remindDate.minusDays(document.getNotifyMe());
        if (today.isEqual(remindDate) || today.isAfter(remindDate)) {
          return true;
        }
      }

    } else if (document.getExpireDate() != null && document.getNotifyMe() == null) {
      if (!documentsUtilsService.isDocumentPeriodic(document)) {
        remindDate = this.documentsUtilsService.toLocalDate(document.getExpireDate());
        if (today.isEqual(remindDate) || today.isAfter(remindDate)) {
          return true;
        }
      } else {
        if (today.isEqual(documentsUtilsService.toLocalDate(document.getNextSent())) || today.isAfter(
            documentsUtilsService.toLocalDate(document.getNextSent()))) {
          document.setLastSent(document.getNextSent());
          numberOfDays = documentsUtilsService.convertDateToDays(document);
          nextSent = documentsUtilsService.toLocalDate(document.getNextSent());
          nextSent = nextSent.plusDays(numberOfDays);
          document.setNextSent(documentsUtilsService.toDate(nextSent));
          documentService.removeStagingTagFromDocument(document);
          documentRepository.save(document);
          return true;
        }
      }
    }
    return false;
  }

  private void activateEntityAudit(AfricinvestEntity africinvestEntity) {
    if (africinvestEntity.getSummary().getType() == AfricinvestEntityEnumType.FUND) {
      fundRepository.findById(africinvestEntity.getId()).ifPresent(fund1 ->
      {
        fund1.setAuditField(!fund1.isAuditField());
        fundRepository.save(fund1);
      });
    }
  }

  private String removeAfterLastSlash(String filePath) {
    int lastIndex = filePath.lastIndexOf('/');
    if (lastIndex != -1) {
      return filePath.substring(0, lastIndex + 1);
    }
    return filePath;
  }

  private void copyFile(String sourceFilePath, String destinationFilePath) {
    try {
      Path source = Path.of(sourceFilePath);
      Path destination = Path.of(destinationFilePath);
      Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
  }

  @Override
  public Long getDocumentPermissionLevel(Long id) {
    Long permissionLevel = 0L;
    Document document = documentRepository.findById(id).orElse(null);
    if (document != null) {
      permissionLevel = calculateDocumentPermissionLevel(document);
    }
    return permissionLevel;
  }

  @Override
  public List<DocumentSourceDto> getDocumentsSources(DocumentSourceDto documentSourceDto) {
    return documentMapper.documentSourceListToDocumentSourceDtoList(
        documentSourceRepository.findByModuleName(documentSourceDto.getModuleName()));
  }

  @Override
  public List<DocumentSourceDto> geAllDocumentsSources() {
    return documentMapper.documentSourceListToDocumentSourceDtoList(
        documentSourceRepository.findAllDocumentSources());
  }

  private Long calculateDocumentPermissionLevel(Document document) {
    Long permissionLevel = 0L;

    Set<OwnedEntity> documentsInvestors = new HashSet<>();
    Set<OwnedEntity> documentsVehicles = new HashSet<>();
    Set<OwnedEntity> documentsContacts = new HashSet<>();
    Set<OwnedEntity> customFieldsDocuments = new HashSet<>();
    Set<OwnedEntity> documentsCompanies = new HashSet<>();
    Set<OwnedEntity> documentsFunds = new HashSet<>();
    Set<OwnedEntity> documentsDeals = new HashSet<>();
    Set<OwnedEntity> documentsCommittees = new HashSet<>();
    String originalSection = document.getDocumentSource() != null ? document.getDocumentSource().getSectionName() : null;
    String originalModule = document.getDocumentSource() != null ? document.getDocumentSource().getModuleName() : null;
    String section = document.getDocumentSource() != null ? document.getDocumentSource().getSectionName() : null;
    String module = document.getDocumentSource() != null ? document.getDocumentSource().getModuleName() : null;

    boolean isCrossModulesSection = isCrossModulesSection(module, section);

    if (module.equals("SPV")) {
      return PrivilegeLevelsConstants.FULL_ACCESS;
    }

    if (module.equals("DEAL")) {
      module = "PIPELINE";
    }
    AccessRightsStaticSectionEnum accessRightsStaticSectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        section, module);
    String sectionName = accessRightsStaticSectionEnum != null ? accessRightsStaticSectionEnum.name() : section;

    if (module.equals("CONTACT") || isCrossModulesSection) {
      if (!isCrossModulesSection) {
        this.processContactsForSection(section, document, documentsContacts, customFieldsDocuments);
        this.extractContactToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "CONTACT");
        if (targetSection != null) {
          this.processContactsForSection(targetSection, document, documentsContacts, customFieldsDocuments);
        }
      }
    }

    if (module.equals("PIPELINE") || isCrossModulesSection) {

      if (DEAL_PROFILE_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "PIPELINE_PROFILE";
      }
      if (DEAL_ESG_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "PIPELINE_ESG";
      }

      if (!isCrossModulesSection) {
        this.processDealSection(section, document, documentsDeals, customFieldsDocuments);
        this.extractDealToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "DEAL");
        if (targetSection != null) {
          this.processDealSection(targetSection, document, documentsDeals, customFieldsDocuments);
        }
      }
    }

    if (module.equals("FUND") || isCrossModulesSection) {

      if (FUND_PROFILE_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "FUND_FUND_RAISING_AND_ACTIVITIES";
      }
      if (FUND_MANAGEMENT_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "FUND_PORTFOLIO_MANAGEMENT";
      }
      if (!isCrossModulesSection) {
        this.processFundsForSection(section, document, documentsFunds);
        this.extractFundToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "FUND");
        if (targetSection != null) {
          this.processFundsForSection(targetSection, document, documentsFunds);
        }
      }
    }

    if (module.equals("COMPANY") || isCrossModulesSection) {

      if (COMPANY_PROFILE_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "COMPANY_PROFILE";
      }

      if (!isCrossModulesSection) {
        this.processCompanyForSection(section, document, documentsCompanies);
        this.extractCompanyToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "COMPANY");
        if (targetSection != null) {
          this.processCompanyForSection(targetSection, document, documentsCompanies);
        }
      }
    }

    if (module.equals("INVESTOR") || isCrossModulesSection) {

      if (INVESTOR_PROFILE_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "INVESTOR_PROFILE";
      }
      if (!isCrossModulesSection) {
        this.processInvestorsForSection(section, document, documentsInvestors, customFieldsDocuments);
        this.extractInvestorToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "INVESTOR");
        if (targetSection != null) {
          this.processInvestorsForSection(targetSection, document, documentsInvestors, customFieldsDocuments);
        }
      }
    }

    if (module.equals("VEHICLE") || isCrossModulesSection) {

      if (VEHICLE_PROFILE_SUB_SECTIONS.contains(sectionName)) {
        sectionName = "VEHICLE_PROFILE";
      }
      if (!isCrossModulesSection) {
        this.processVehiclesForSection(section, document, documentsVehicles, customFieldsDocuments);
        this.extractInvestorToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      } else {
        String targetSection = getTargetSectionForModule(originalModule, originalSection, "VEHICLE");
        if (targetSection != null) {
          this.processVehiclesForSection(targetSection, document, documentsVehicles, customFieldsDocuments);
        }
      }
    }

    if (module.equals("COMMITTEE")) {
      this.processCommitteesForSection(section, document, documentsCommittees);
    }

    Map<Long, Long> privilegeMap = new HashMap<>();

    if (isCrossModulesSection) {
      privilegeMap.putAll(getCrossModulePrivilegesSelective(originalModule, originalSection, document,
          documentsDeals, documentsContacts, customFieldsDocuments, documentsCompanies,
          documentsFunds, documentsInvestors, documentsVehicles, module, sectionName));

    } else {

      privilegeMap.putAll(
          accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsContacts, module, sectionName));

      privilegeMap.putAll(
          accessRightsDefaultService.getPrivilegeLevelMapBySection(customFieldsDocuments, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsCompanies, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsFunds, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsDeals, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsInvestors, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsVehicles, module, sectionName));

      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsCommittees, module, sectionName));
    }

    for (Map.Entry<Long, Long> privilegeEntry : privilegeMap.entrySet()) {
      permissionLevel = Math.max(privilegeEntry.getValue(), permissionLevel);
    }

    return permissionLevel;
  }

  private Map<Long, Long> getCrossModulePrivilegesSelective(String sourceModule, String sourceSection, Document document,
      Set<OwnedEntity> documentsDeals, Set<OwnedEntity> documentsContacts, Set<OwnedEntity> customFieldsDocuments,
      Set<OwnedEntity> documentsCompanies, Set<OwnedEntity> documentsFunds, Set<OwnedEntity> documentsInvestors,
      Set<OwnedEntity> documentsVehicles, String module, String sectionName) {

    if (isActivityRelatedCrossSection(sourceSection)) {
      return getCrossModulePrivilegesForActivities(document, documentsDeals, documentsContacts,
          documentsCompanies, documentsFunds, documentsInvestors, documentsVehicles, module, sectionName);
    }

    if (isCashflowRelatedCrossSection(sourceSection)) {
      return getCrossModulePrivilegesForCashflow(document, documentsDeals, documentsFunds, module, sectionName);
    }

    return getDefaultCrossModulePrivileges(sourceModule, sourceSection, documentsDeals, documentsContacts,
        customFieldsDocuments, documentsCompanies, documentsFunds, documentsInvestors, documentsVehicles,
        module, sectionName);
  }

  private Map<Long, Long> getCrossModulePrivilegesForActivities(Document document, Set<OwnedEntity> documentsDeals,
      Set<OwnedEntity> documentsContacts, Set<OwnedEntity> documentsCompanies,
      Set<OwnedEntity> documentsFunds, Set<OwnedEntity> documentsInvestors, Set<OwnedEntity> documentsVehicles,
      String module, String sectionName) {

    Map<Long, Long> privilegeMap = new HashMap<>();

    List<Activity> relatedActivities = getActivitiesRelatedToDocument(document);

    for (Activity activity : relatedActivities) {
      Set<AfricinvestEntitySummary> relatedEntities = activity.getRelatedTo();

      for (AfricinvestEntitySummary entitySummary : relatedEntities) {
        switch (entitySummary.getType()) {
          case DEAL:
            if (!documentsDeals.isEmpty()) {
              privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                  documentsDeals, "PIPELINE", "PIPELINE_PROFILE"));
            }
            break;
          case FUND:
            if (!documentsFunds.isEmpty()) {
              privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                  documentsFunds, "FUND", "FUND_FUND_RAISING_AND_ACTIVITIES"));
            }
            break;
          case COMPANY:
            if (!documentsCompanies.isEmpty()) {
              privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                  documentsCompanies, "COMPANY", "COMPANY_PROFILE"));
            }
            break;
          case INVESTOR:
            if (AfricinvestEntityEnumType.VEHICLE.toString().equals(entitySummary.getSubType())) {
              if (!documentsVehicles.isEmpty()) {
                privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                    documentsVehicles, "VEHICLE", "VEHICLE_ACTIVITIES"));
              }
            } else if (!documentsInvestors.isEmpty()) {
              privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                  documentsInvestors, "INVESTOR", "INVESTOR_ACTIVITIES"));
            }
            break;
          case CONTACT:
            if (!documentsContacts.isEmpty()) {
              privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
                  documentsContacts, "CONTACT", sectionName));
            }
            break;
        }
      }

      List<Contact> extParticipants = activity.getExtParticipants();
      if (!extParticipants.isEmpty() && !documentsContacts.isEmpty()) {
        privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
            documentsContacts, "CONTACT", sectionName));
      }
    }

    return privilegeMap;
  }

  private List<Activity> getActivitiesRelatedToDocument(Document document) {
    List<Activity> relatedActivities = new ArrayList<>(activityRepository.findActivitiesByDocumentId(document.getId()));
    return relatedActivities;
  }

  private Map<Long, Long> getCrossModulePrivilegesForCashflow(Document document, Set<OwnedEntity> documentsDeals,
      Set<OwnedEntity> documentsFunds, String module, String sectionName) {

    Map<Long, Long> privilegeMap = new HashMap<>();

    if (!documentsDeals.isEmpty()) {
      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
          documentsDeals, "PIPELINE", "PIPELINE_INVESTMENT_CASHFLOW"));
    }

    if (!documentsFunds.isEmpty()) {
      privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(
          documentsFunds, "FUND", "FUND_PORTFOLIO_MANAGEMENT"));
    }

    return privilegeMap;
  }

  private Map<Long, Long> getDefaultCrossModulePrivileges(String sourceModule, String sourceSection,
      Set<OwnedEntity> documentsDeals, Set<OwnedEntity> documentsContacts, Set<OwnedEntity> customFieldsDocuments,
      Set<OwnedEntity> documentsCompanies, Set<OwnedEntity> documentsFunds, Set<OwnedEntity> documentsInvestors,
      Set<OwnedEntity> documentsVehicles, String module, String sectionName) {

    Map<Long, Long> privilegeMap = new HashMap<>();
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsContacts, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(customFieldsDocuments, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsCompanies, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsFunds, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsDeals, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsInvestors, module, sectionName));
    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapBySection(documentsVehicles, module, sectionName));

    return privilegeMap;
  }

  private boolean isActivityRelatedCrossSection(String section) {
    return DocumentModuleSectionConstants.ACTIVITIES_SECTIONS.stream()
        .anyMatch(sharedSection -> sharedSection.equals(section));
  }

  private boolean isCashflowRelatedCrossSection(String section) {
    return DocumentSections.Deal.INVESTMENT_AND_CASHFLOW.equals(section) ||
        DocumentSections.Fund.CASHFLOWS.equals(section);
  }

  private boolean isCrossModulesSection(String module, String section) {
    return Optional.ofNullable(SHARED_SECTIONS.get(module))
        .orElse(Collections.emptyList())
        .contains(section);
  }

  public String getTargetSectionForModule(String sourceModule, String sourceSection, String targetModule) {
    if (sourceModule == null || sourceSection == null || targetModule == null) {
      return null;
    }
    if (sourceModule.equals(targetModule)) {
      return sourceSection;
    }

    return Optional.ofNullable(CROSS_MODULE_SECTION_MAPPING.get(sourceModule))
        .map(sectionMappings -> sectionMappings.get(sourceSection))
        .orElse(Collections.emptyList())
        .stream()
        .filter(pair -> targetModule.equals(pair.getModuleName()))
        .findFirst()
        .map(DocumentSourceNameDto::getSectionName)
        .orElse(null);
  }

  private void processCompanyForSection(String section, Document document, Set<OwnedEntity> documentsCompanies) {
    switch (section) {
      case DocumentSections.Company.DOCUMENTS:
        if (document.getCompany() != null) {
          documentsCompanies.add(document.getCompany());
        }
        break;

      case DocumentSections.Company.ACTIVITIES_AND_MEETINGS:
        this.extractActivitiesRelatedCompanies(document, documentsCompanies);
        break;

      case DocumentSections.Company.FOLLOW_UP:
        this.extractFollowUpRelatedCompanies(document, documentsCompanies);
        break;

      default:
        break;
    }
  }

  private void processDealSection(String section, Document document, Set<OwnedEntity> documentsDeals,
      Set<OwnedEntity> customFieldsDocuments) {
    switch (section) {
      case DocumentSections.Deal.DOCUMENTS:
        if (document.getDeal() != null) {
          documentsDeals.add(document.getDeal());
        }
        break;

      case DocumentSections.Deal.FOLLOW_UP:
        documentsDeals.addAll(dealRepository.findDealsByFollowUpsDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.FORUM:
        documentsDeals.addAll(dealRepository.findFundsByPostDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.FEES:
        documentsDeals.addAll(dealRepository.findFundsByFeesDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.FINANCIALS:
      case DocumentSections.Deal.METRICS:
      case DocumentSections.Deal.IMPACT_DATA:
        documentsDeals.addAll(dealRepository.findFundsByMetricsDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.ACTIVITIES_AND_MEETINGS:
        documentsDeals.addAll(dealRepository.findDealsByMeetingDocumentId(document.getId()));
        documentsDeals.addAll(dealRepository.findDealsByActivityDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.ESGFIRSTTAP:
        this.extractDealToDocumentsESGSnapshotRelatedToCustomFields(document, customFieldsDocuments);
        break;

      case DocumentSections.Deal.SHAREHOLDERS_AND_GOVERNANCE:
        documentsDeals.addAll(dealRepository.findDealsByShareholdingDocumentId(document.getId()));
        documentsDeals.addAll(dealRepository.findDealsByAffiliateDocumentId(document.getId()));
        documentsDeals.addAll(dealRepository.findDealsByCapitalizationDocumentId(document.getId()));
        documentsDeals.addAll(dealRepository.findDealsByShareholdingDocumentHistoryDocumentId(document.getId()));
        this.extractDealToDocumentsRelatedToShareholdingCustomFields(document, customFieldsDocuments);
        break;

      case DocumentSections.Deal.VALUATION:
        documentsDeals.addAll(dealRepository.findDealsByValuationDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.ESG_DOCUMENTS:
        documentsDeals.addAll(dealRepository.findDealsByEsgDocumentId(document.getId()));
        break;

      case DocumentSections.Deal.STAKEHOLDERS:
        this.extractDealToDocumentsRelatedToStakeholdersCustomFields(document, customFieldsDocuments);
        break;
      case DocumentSections.Deal.CHECKLIST:
        documentsDeals.addAll(this.getDealsIdByDocumentId(document.getId()));
        break;
      case DocumentSections.Deal.INVESTMENT_AND_CASHFLOW:

        List<CashflowFieldValues> fundCashflowValuesTypeFile = getCashflowFieldsValuesRelatedToCashflowFieldTypeFile();
        Map<Long, Long> map = this.getDocIdCashFlowValueIdMap(fundCashflowValuesTypeFile);
        Long cashflowFieldValueId = map.get(document.getId());
        documentsDeals.addAll(dealRepository.findDealsByCashflowFieldValueId(cashflowFieldValueId));
        break;
      default:
        break;
    }
  }

  Map<Long, Long> getDocIdCashFlowValueIdMap(List<CashflowFieldValues> cashflowFieldsValuesTypeFile) {
    Map<Long, Long> docIdCashFlowValueIdMap = new HashMap<>();
    cashflowFieldsValuesTypeFile.forEach(cfv -> {
      List<CashflowFieldSingularValue> singularValues = cfv.getValues();
      for (CashflowFieldSingularValue singularValue : singularValues) {
        List<Long> ids = extractDocumentIdsFromJson(singularValue.getValue(), true);
        ids.forEach(docId -> {
          docIdCashFlowValueIdMap.put(docId, cfv.getId());
        });
      }
    });
    return docIdCashFlowValueIdMap;
  }

  private List<Long> extractDocumentIdsFromJson(String jsonString, boolean isCustomFieldRelated) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);

      return isCustomFieldRelated
          ? extractIdsFromArray(rootNode)
          : extractIdsFromJsonObject(rootNode);
    } catch (Exception e) {
      return Collections.emptyList();
    }
  }

  private List<Long> extractIdsFromArray(JsonNode arrayNode) {
    if (!arrayNode.isArray()) {
      return Collections.emptyList();
    }

    return StreamSupport.stream(arrayNode.spliterator(), false)
        .map(node -> node.get("id"))
        .filter(Objects::nonNull)
        .filter(JsonNode::isNumber)
        .map(JsonNode::asLong)
        .collect(Collectors.toList());
  }

  public List<Long> extractIdsFromJsonObject(JsonNode jsonNode) {
    List<Long> documentIds = new ArrayList<>();

    if (jsonNode.isArray()) {
      documentIds.addAll(extractIdsFromArray(jsonNode));
    } else if (jsonNode.isObject()) {
      jsonNode.fields().forEachRemaining(entry -> {
        JsonNode value = entry.getValue();
        if (value.isArray()) {
          documentIds.addAll(extractIdsFromArray(value));
        }
      });
    }

    return documentIds;
  }

  List<CashflowFieldValues> getCashflowFieldsValuesRelatedToCashflowFieldTypeFile() {
    List<CashflowFieldValues> cashflowFieldsValuesTypeFile = cashflowFieldsValuesRepository.findAllByCashflowFieldType(
        CashflowFieldTypeEnum.FILE);
    return cashflowFieldsValuesTypeFile;
  }

  private void processContactsForSection(String section, Document document,
      Set<OwnedEntity> documentsContacts,
      Set<OwnedEntity> customFieldsDocuments) {
    switch (section) {
      case DocumentSections.Contact.DOCUMENTS -> {
        if (document.getContact() != null) {
          documentsContacts.add(document.getContact());
        }
      }
      case DocumentSections.Contact.ACTIVITIES -> {
        this.extractActivitiesRelatedContacts(document, documentsContacts);
      }
      case DocumentSections.Contact.KYC -> {
        this.extractContactKycRelatedContacts(document, documentsContacts);
        this.extractContactToDocumentsKYCRelatedToCustomFields(document, customFieldsDocuments);
      }
      case DocumentSections.Contact.FOLLOW_UP -> {
        this.extractFollowUpContacts(document, documentsContacts);
      }
    }
  }

  private void processInvestorsForSection(String section, Document document,
      Set<OwnedEntity> documentsInvestors,
      Set<OwnedEntity> customFieldsDocuments) {
    switch (section) {
      case DocumentSections.Investor.KYC_DOCUMENTS -> {
        if (document.getInvestor() != null) {
          if (document.getInvestor().getEntitySubType().equals("Investor")) {
            documentsInvestors.add(document.getInvestor());
          }
        }
      }
      case DocumentSections.Investor.KYC -> {
        documentsInvestors.addAll(investorRepository.findInvestorByKycInvestorDocumentId(document.getId())); // to be verified
        this.extractInvestorKycToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      }
      case DocumentSections.Investor.BANK_ACCOUNTS -> {
        documentsInvestors.addAll(investorRepository.findInvestorsByBankAccountDocumentId(document.getId()));
      }
      case DocumentSections.Investor.FUND_RAISING -> {
        documentsInvestors.addAll(investorRepository.findInvestorsByFundRaisingDocumentId(document.getId()));
      }
      case DocumentSections.Investor.FOLLOW_UP -> {
        documentsInvestors.addAll(investorRepository.findInvestorsByFollowUpDocumentId(document.getId()));
      }
      case DocumentSections.Investor.ACTIVITIES -> {
        documentsInvestors.addAll(investorRepository.findInvestorsByActivityDocumentId(document.getId()));
      }
    }
  }

  private void processVehiclesForSection(String section, Document document,
      Set<OwnedEntity> documentsVehicles,
      Set<OwnedEntity> customFieldsDocuments) {
    switch (section) {
      case DocumentSections.Investor.KYC_DOCUMENTS -> {
        if (document.getInvestor() != null) {
          if (document.getInvestor().getEntitySubType().equals("Vehicle")) {
            documentsVehicles.add(document.getInvestor());
          }
        }
      }
      case DocumentSections.Investor.KYC -> {
        documentsVehicles.addAll(investorVehicleRepository.findInvestorVehicleByKycInvestorDocumentId(document.getId()));
        this.extractInvestorVehicleKycToDocumentsRelatedToCustomFields(document, customFieldsDocuments);
      }
      case DocumentSections.Investor.BANK_ACCOUNTS -> {
        documentsVehicles.addAll(investorVehicleRepository.findInvestorVehiclesBankAccountByDocumentId(document.getId()));
      }
      case DocumentSections.Investor.FUND_RAISING -> {
        documentsVehicles.addAll(investorVehicleRepository.findInvestorVehiclesByFundraisingDocumentId(document.getId()));
      }
      case DocumentSections.Investor.FOLLOW_UP -> {
        documentsVehicles.addAll(investorVehicleRepository.findVehiclesByFollowUpDocumentId(document.getId()));
      }
      case DocumentSections.Investor.ACTIVITIES -> {
        documentsVehicles.addAll(investorVehicleRepository.findVehiclesByActivityDocumentId(document.getId()));
      }
    }
  }

  private void processCommitteesForSection(String section, Document document,
      Set<OwnedEntity> committeeOwnedEntities) {
    switch (section) {
      case DocumentSections.Committee.PROFILE -> {
        committeeOwnedEntities.addAll(committeeMeetingRepository.findCommitteeMeetingByDocumentId(document.getId()));
      }
      case DocumentSections.Committee.FOLLOW_UP -> {
        committeeOwnedEntities.addAll(committeeMeetingRepository.findByFollowUpDocumentId(document.getId()));
      }
    }
  }

  private void processFundsForSection(String section, Document document, Set<OwnedEntity> documentsFunds) {
    switch (section) {
      case DocumentSections.Fund.DOCUMENTS -> {
        if (document.getAfricinvestEntity() != null) {
          Fund fund = fundRepository.findById(document.getAfricinvestEntity().getId()).orElse(null);
          if (fund != null) {
            documentsFunds.add(fund);
          }
        }
      }
      case DocumentSections.Fund.FOLLOW_UP -> {
        List<Fund> fundsRelatedToFollowUp = fundRepository.findFundsByFollowUpDocumentId(document.getId());
        if (!fundsRelatedToFollowUp.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToFollowUp);
        }
      }
      case DocumentSections.Fund.FORUM -> {
        List<Fund> fundsRelatedToForum = fundRepository.findFundsByPostDocumentId(document.getId());
        if (!fundsRelatedToForum.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToForum);
        }
      }
      case DocumentSections.Fund.EVENT -> {
        List<Fund> fundsRelatedToEvent = fundRepository.findFundIdsByEventDocumentId(document.getId());
        if (!fundsRelatedToEvent.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToEvent);
        }
      }
      case DocumentSections.Fund.FUNDRAISING -> {
        List<Fund> fundsRelatedToFundRaising = fundRepository.findFundIdsByFundRaisingDocumentId(document.getId());
        if (!fundsRelatedToFundRaising.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToFundRaising);
        }
      }
      case DocumentSections.Fund.MEETINGS -> {
        List<Fund> fundsRelatedToActivity = fundRepository.findFundIdsByFundActivityDocumentId(document.getId());
        if (!fundsRelatedToActivity.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToActivity);
        }
      }
      case DocumentSections.Fund.CASHFLOWS -> {
        List<CashflowFieldValues> fundCashflowValuesTypeFile = getCashflowFieldsValuesRelatedToCashflowFieldTypeFile();
        Map<Long, Long> map = this.getDocIdCashFlowValueIdMap(fundCashflowValuesTypeFile);
        Long cashflowFieldValueId = map.get(document.getId());

        List<Fund> fundsRelatedToCashflows = fundRepository.findFundsByCashflowFieldValueId(cashflowFieldValueId);
        if (!fundsRelatedToCashflows.isEmpty()) {
          documentsFunds.addAll(fundsRelatedToCashflows);
        }
      }
    }
  }

  private void extractActivitiesRelatedContacts(Document document, Set<OwnedEntity> activitiesDocumentsContacts) {
    Set<Contact> activitiesExternalParticipants = contactRepository.findExternalParticipantsContactsByDocumentId(document.getId());
    Set<Contact> activitiesRelatedToContacts = contactRepository.findContactsByActivityDocumentId(document.getId());
    activitiesDocumentsContacts.addAll(activitiesExternalParticipants);
    activitiesDocumentsContacts.addAll(activitiesRelatedToContacts);
  }

  private void extractFollowUpContacts(Document document, Set<OwnedEntity> activitiesDocumentsContacts) {
    Set<Contact> followUpRelatedToContacts = contactRepository.findContactsByFollowUpDocumentId(document.getId());
    activitiesDocumentsContacts.addAll(followUpRelatedToContacts);
  }

  private void extractContactKycRelatedContacts(Document document, Set<OwnedEntity> entities) {
    if (document.getKycContact() != null && document.getKycContact().getContact() != null) {
      entities.add(document.getKycContact().getContact());
    }
  }

  private void extractDealToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, dealRepository::findBySubmittedFormId);
  }

  private void extractDealToDocumentsRelatedToShareholdingCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, dealRepository::findDealsByShareholdingSubmittedFormId);
  }

  private void extractDealToDocumentsRelatedToStakeholdersCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, dealRepository::findDealsByEsgStakeholderSubmittedFormId);
  }

  private void extractDealToDocumentsESGSnapshotRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, dealRepository::findDealsByFicheEsgSubmittedFormId);
  }

  private void extractContactToDocumentsKYCRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, contactRepository::findContactsKycContactBySubmittedFormId);
  }

  private void extractContactToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, contactRepository::findBySubmittedFormId);
  }

  private void extractInvestorToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, investorRepository::findBySubmittedFormId);
  }

  private void extractInvestorKycToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, investorRepository::findInvestorsKycContactBySubmittedFormId);
  }

  private void extractInvestorVehicleKycToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities,
        investorVehicleRepository::findInvestorsVehiclesKycBySubmittedFormId);
  }

  private void extractCompanyToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, companyRepository::findBySubmittedFormId);
  }

  private void extractFundToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities) {
    extractEntitiesToDocumentsRelatedToCustomFields(document, entities, fundRepository::findBySubmittedFormId);
  }

  private void extractEntitiesToDocumentsRelatedToCustomFields(Document document, Set<OwnedEntity> entities,
      Function<Long, List<? extends OwnedEntity>> repository) {
    Map<Long, Long> documentToFormMap = new HashMap<>();
    this.buildFormToDocumentsMap(documentToFormMap);
    Long formId = this.getFormIdByDocumentId(document.getId(), documentToFormMap);
    List<? extends OwnedEntity> relatedEntities = formId != null ? repository.apply(formId) : new ArrayList<>();
    entities.addAll(relatedEntities);
  }

  private void extractActivitiesRelatedCompanies(Document document, Set<OwnedEntity> activitiesDocumentsCompanies) {
    Set<Company> companies = companyRepository.findCompaniesByActivityDocumentId(document.getId());
    activitiesDocumentsCompanies.addAll(companies);
  }

  private void extractFollowUpRelatedCompanies(Document document, Set<OwnedEntity> activitiesDocumentsCompanies) {
    Set<Company> companies = companyRepository.findCompaniesByFollowUpDocumentId(document.getId());
    activitiesDocumentsCompanies.addAll(companies);
  }

  private void buildFormToDocumentsMap(
      Map<Long, Long> documentToFormMap) {
    List<SubmittedForm> submittedForms = submittedFormRepository.findAll();
    for (SubmittedForm submittedForm : submittedForms) {
      Long formId = submittedForm.getId();
      List<Long> documentIds = this.extractDocumentIdsFromForm(submittedForm);
      if (!documentIds.isEmpty() && formId != null) {
        for (Long docId : documentIds) {
          documentToFormMap.put(docId, formId);
        }
      }
    }
  }

  private List<Long> extractDocumentIdsFromForm(SubmittedForm form) {
    List<Long> documentIds = new ArrayList<>();

    for (CustomFieldValue fieldValue : form.getCustomFieldValues()) {
      CustomField field = fieldValue.getCustomField();
      if (field != null && field.getFieldType() == CustomFieldTypeEnum.file) {
        for (SingularValue value : fieldValue.getValues()) {
          String json = value.getValue();
          if (json != null && !json.isEmpty()) {
            documentIds.addAll(this.extractDocumentIds(json));
          }
        }
      }
    }
    return documentIds;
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

  private String getSectionNameByDocumentId(Long documentId, Map<Long, String> documentToSectionMap) {
    if (documentId == null) {
      return null;
    }
    if (!documentToSectionMap.containsKey(documentId)) {
      return null;
    }
    return documentToSectionMap.get(documentId);
  }

  public Long getFormIdByDocumentId(Long documentId, Map<Long, Long> documentToFormMap) {
    if (documentId == null) {
      return null;
    }
    if (!documentToFormMap.containsKey(documentId)) {
      return null;
    }
    return documentToFormMap.get(documentId);
  }

  public List<OwnedEntity> getDealsIdByDocumentId(Long targetDocumentId) {
    List<ChecklistData> allChecklistData = checklistDataRepository.findAll();
    List<OwnedEntity> matchingDealsList = new ArrayList<>();

    for (ChecklistData checklistData : allChecklistData) {
      String jsonString = checklistData.getSubmission();
      if (jsonString != null && !jsonString.isEmpty()) {
        List<Long> documentIds = this.extractChecklistDocumentIds(jsonString);
        if (documentIds.contains(targetDocumentId)) {
          if (checklistData.getWorkflowInstance() != null &&
              checklistData.getWorkflowInstance().getDynamicLifeCycle() != null &&
              checklistData.getWorkflowInstance().getDynamicLifeCycle().getDeal() != null) {
            matchingDealsList.add(checklistData.getWorkflowInstance().getDynamicLifeCycle().getDeal());
          }
        }
      }
    }
    return matchingDealsList;
  }

  public List<Long> extractChecklistDocumentIds(String jsonString) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);
      return extractChecklistDocumentIds(rootNode);
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  public List<Long> extractChecklistDocumentIds(JsonNode jsonNode) {
    return StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(jsonNode.fields(), Spliterator.ORDERED),
            false)
        .filter(entry -> entry.getKey().startsWith(UPLOAD_COMPONENT_PREFIX))
        .map(Map.Entry::getValue)
        .filter(JsonNode::isArray)
        .flatMap(arrayNode -> StreamSupport.stream(arrayNode.spliterator(), false))
        .map(documentNode -> documentNode.get("id"))
        .filter(Objects::nonNull)
        .filter(JsonNode::isNumber)
        .map(JsonNode::asLong)
        .collect(Collectors.toList());
  }
}
