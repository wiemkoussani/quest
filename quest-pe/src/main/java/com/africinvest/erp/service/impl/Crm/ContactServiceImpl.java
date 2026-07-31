package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.ContactRelationMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactEmail;
import com.africinvest.erp.domain.crm.KycContact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactEmailRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.KycContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.fund.FundMeetingRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.repository.parameter.EntityChangeLogEventRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingCapitalIncreaseParameterRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSimpleParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Crm.IActivitySearchService;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.audit.AuditUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements IContactService {

  private static final String SHOW_EMAIL_OPERATION = "showPrivateEmail";
  private static final String SHOW_PHONE_OPERATION = "showPrivatePhone";
  private static final String SHOW_DOCUMENT_OPERATION = "showPrivateDocument";
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ContactRepository contactRepository;
  private final ActivityRepository activityRepository;
  private final LocationRepository locationRepository;
  private final RelationRepository relationRepository;
  private final DocumentRepository documentRepository;
  private final SessionBean sessionBean;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final OperationRepository operationRepository;
  private final RoleRepository roleRepository;
  private final AIUserRepository userRepository;
  private final EntityChangeLogEventRepository entityChangeLogEventRepository;
  private final FicheESGRepository ficheEsgRepository;
  private final FundRaisingRepository fundRaisingRepository;
  private final FundMeetingRepository fundMeetingRepository;
  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
  private final ShareholdingCapitalIncreaseParameterRepository
      shareholdingCapitalIncreaseParameterRepository;
  private final KycContactRepository kycContactRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final ISubmittedFormService submittedFormService;
  private final StakeholderRepository stakeholderRepository;
  private final IEdmService edmService;
  private final ContactMapper contactMapper;
  private final ContactRelationMapper contactRelationMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final AuditUtils auditUtils;
  @Lazy
  private final IActivitySearchService activitySearchService;
  private final IDocumentService documentService;
  private final ContactEmailRepository contactEmailRepository;
  private final ConflictedOutlookContactRepository conflictedOutlookContactRepository;
  private final IComplianceAlertService complianceAlertService;
  private final FollowUpRepository followUpRepository;
  private final MeetingRepository meetingRepository;

  @Override
  public List<AfricinvestEntityDto> addContactToEntityMainContacts(
      List<AfricinvestEntityDto> contactsDto, Long companyId)
      throws AfricinvestEntitySummaryNotFoundException,
      CompanyNotFoundException,
      InvestorNotFoundException {

    Supplier<AfricinvestEntitySummaryNotFoundException> entityNotFoundExceptionSupplier =
        AfricinvestEntitySummaryNotFoundException::new;
    List<Long> contactsIds = contactsDto.stream().map(AfricinvestEntityDto::getId).toList();

    AfricinvestEntitySummary africinvestEntitySummary =
        africinvestEntitySummaryRepository.findById(companyId).orElse(null);
    if (africinvestEntitySummary != null) {
      if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        Optional<Company> companyOptional = companyRepository.findById(companyId);
        if (companyOptional.isPresent()) {
          Company company = companyOptional.get();
          Set<Contact> contactList = new HashSet<>();

          for (Long entitySummary : contactsIds) {

            Contact contact =
                contactRepository
                    .findById(entitySummary)
                    .orElseThrow(entityNotFoundExceptionSupplier);
            Optional<AfricinvestEntitySummary> entitySummaryOptional =
                africinvestEntitySummaryRepository.findById(entitySummary);
            contactList.add(contact);

            iContactDynamicLinkService.saveDynamicLinks(companyId, entitySummary, company, contact, entitySummaryOptional);
          }
          if (company.getContacts() == null) {
            company.setContacts(new HashSet<>());
          }
          company.getContacts().addAll(contactList);
          company.setAuditField(!company.getAuditField());
          auditUtils.activateDealAudit(company);
        }
      } else if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        for (Long id : contactsIds) {
          Contact contact =
              contactRepository.findById(id).orElseThrow(entityNotFoundExceptionSupplier);
          contact.setEmployerShortcut(africinvestEntitySummary);
          contactRepository.save(contact);
        }
      }
    }

    return contactsDto;
  }

  @Override
  public List<AfricinvestEntityDto> setContactsEmployer(
      List<AfricinvestEntityDto> contactsDto, Long companyId)
      throws AfricinvestEntitySummaryNotFoundException, CompanyNotFoundException {

    Optional<Company> companyOptional = companyRepository.findById(companyId);
    if (companyOptional.isEmpty()) {
      throw new CompanyNotFoundException();
    }

    Company company = companyOptional.get();

    List<Long> contactsIds = contactsDto.stream().map(AfricinvestEntityDto::getId).toList();

    Supplier<AfricinvestEntitySummaryNotFoundException> entityNotFoundExceptionSupplier =
        AfricinvestEntitySummaryNotFoundException::new;

    for (Long id : contactsIds) {

      Contact contact = contactRepository.findById(id).orElseThrow(entityNotFoundExceptionSupplier);

      Optional<AfricinvestEntitySummary> entitySummaryOptional =
          africinvestEntitySummaryRepository.findById(id);

      contact.setEmployerShortcut(company.getSummary());

      iContactDynamicLinkService.createEmployerDynamicLink(companyId, id, company, contact, entitySummaryOptional);
    }
    return contactsDto;
  }


  @Override
  @Transactional
  public ContactDto getContact(Long id, Integer revisionId) throws ContactNotFoundException {
    Contact contact = this.findContactFromRepository(id, revisionId);
    if (contact == null) {
      throw new ContactNotFoundException();
    } else {
      ContactDto dto = contactMapper.contactToContactDto(contact);
      AIUser currentUser = userRepository.findById(sessionBean.getUserId()).orElse(null);
      dto.setFollowed(currentUser.getFollowedContacts().contains(contact));
      if (contact.isExclusiveMail() && !isVisibleForLoggedUser(ContactInfoEnum.EMAIL)) {
        dto.getInfos().removeIf(info -> info.getInfoType().equals(ContactInfoEnum.EMAIL));
      }
      if (contact.isExclusivePhone() && !isVisibleForLoggedUser(ContactInfoEnum.PHONE)) {
        dto.getInfos().removeIf(info -> info.getInfoType().equals(ContactInfoEnum.PHONE));
      }
      if (contact.getDocuments() != null) {
        for (Document doc : contact.getDocuments()) {
          if (doc.isExclusive() ? isVisibleDocumentForLoggedUser() : true) {
            dto.getDocuments().add(documentMapper.documentToDocumentDto(doc));
          }
        }
      }

      AfricinvestEntitySummary employee = contact.getEmployerShortcut();
      AfricinvestEntity parentGroup;
      if (employee != null
          && (employee.getType().equals(AfricinvestEntityEnumType.INVESTOR)
          && employee.getCategory().equals(AfricinvestEntityCategoryEnum.COMPANY))) {
        Investor investor = investorRepository.findById(employee.getId()).get();
        parentGroup =
            companyRepository.findById(investor.getInvestorEntity().getId()).get().getParentGroup();
        dto.setParentGroup(
            parentGroup != null
                ? africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(parentGroup)
                : null);
      } else if (employee != null
          && (employee.getType().equals(AfricinvestEntityEnumType.COMPANY))) {
        parentGroup = companyRepository.findById(employee.getId()).get().getParentGroup();
        dto.setParentGroup(
            parentGroup != null
                ? africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(parentGroup)
                : null);
      } else {
        dto.setParentGroup(null);
      }

      dto.getCategories().addAll(iContactDynamicLinkService.mergeContactDynamicLinksCategories(contact));

      dto.setOwnerUpdatable(isOwnerFieldUpdatable(contact));
      return dto;
    }
  }


  @Transactional
  public boolean isOwnerFieldUpdatable(Contact contact) {
    if (contact.getContactOwner().isEmpty()) {
      return true;
    }

    Set<String> operations = sessionBean.getUserRolesAndOps().getRoles().stream().map(Role::getOperations).flatMap(Set::stream)
        .map(Operation::getOperation)
        .collect(Collectors.toSet());
    if (operations.contains("ownerUpdateSuperPrivilege")) {
      return true;
    }

    Set<Long> ownersIds = contact.getContactOwner().stream().map(AfricinvestEntity::getId).collect(Collectors.toSet());
    return ownersIds.contains(sessionBean.getUserId());
  }

  @Override
  @Transactional
  public ContactOverviewDto getContactOverview(Long id, Integer revisionId) throws ContactNotFoundException {
    Contact contact = this.findContactFromRepository(id, revisionId);
    if (contact == null) {
      throw new ContactNotFoundException();
    } else {
      ContactOverviewDto dto = contactMapper.contactToContactOverviewDto(contact);
      List<ActivityDto> activities = activitySearchService.findActivitiesByExtParticipants(id, revisionId);
      dto.setActivities(activities);
      AIUser currentUser = userRepository.findById(sessionBean.getUserId()).orElse(null);
      dto.setFollowed(currentUser.getFollowedContacts().contains(contact));

      dto.getCategories().addAll(iContactDynamicLinkService.mergeContactDynamicLinksCategories(contact));
      return dto;
    }
  }

  @Transactional
  @Override
  public boolean isVisibleForLoggedUser(ContactInfoEnum infoType, AIUser... user) {
    AIUser currentUser;
    if (sessionBean.getUser() != null) {
      currentUser = sessionBean.getUser();
    } else {
      currentUser = Arrays.stream(user).findFirst().get();
    }
    Operation operation =
        (infoType.equals(ContactInfoEnum.EMAIL))
            ? operationRepository.findByOperation(SHOW_EMAIL_OPERATION)
            : operationRepository.findByOperation(SHOW_PHONE_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<>();
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      operations.addAll(currentRole.getOperations());
      List<AIUser> blackList =
          (infoType.equals(ContactInfoEnum.EMAIL))
              ? currentRole.getEmailBlacklist()
              : currentRole.getPhoneBlacklist();
      if (operations.contains(operation) && !blackList.contains(currentUser)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public Contact findContactFromRepository(Long contactId, Integer revisionId) {
    if (revisionId == null) {
      return contactRepository.findById(contactId).orElse(null);
    } else {
      return contactRepository.findContactAtSpecificRevision(contactId, revisionId);
    }
  }

  @Transactional
  @Override
  public boolean isVisibleDocumentForLoggedUser() {
    AIUser currentUser = sessionBean.getUser();
    Operation operation = operationRepository.findByOperation(SHOW_DOCUMENT_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<>();
      operations.addAll(role.getOperations());
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      if (operations.contains(operation)
          && !currentRole.getDocumentBlacklist().contains(currentUser)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void addContactsFromCSVFile(Long documentId) {
    String[] FILE_HEADER_MAPPING = {"First name", "Last name", "Age"};
    Document document = documentRepository.findById(documentId).orElse(null);

    Reader fileReader = null;
    CSVParser csvFileParser = null;

    CSVFormat csvFileFormat = CSVFormat.DEFAULT.withHeader(FILE_HEADER_MAPPING);

    try {
      // Create a new list of student to be filled by CSV file data
      List<Contact> contacts = new ArrayList<>();

      // initialize FileReader object
      if (document.getData() != null) {
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(document.getData());
        fileReader = new InputStreamReader(byteArrayInputStream, StandardCharsets.UTF_8);
      }

      // initialize CSVParser object
      csvFileParser = new CSVParser(fileReader, csvFileFormat);

      // Get a list of CSV file records
      List<CSVRecord> csvRecords = csvFileParser.getRecords();

      // Read the CSV file records starting from the second record to skip
      // the header
      for (int i = 1; i < csvRecords.size(); i++) {
        CSVRecord record = (CSVRecord) csvRecords.get(i);
        // Create a new student object and fill his data
        Contact contact = new Contact();
        contact.setFirstName(record.get("First name"));
        contact.setLastName(record.get("Last name"));
        contacts.add(contact);
      }

      for (Contact c : contacts) {
        System.out.print(c.getFirstName() + " " + c.getLastName());
      }

    } catch (Exception e) {
      System.out.println("Error in CsvFileReader !!!");
      logger.error("An error occurred", e);
    } finally {
      try {
        fileReader.close();
        csvFileParser.close();
      } catch (IOException e) {
        System.out.println("Error while closing fileReader/csvFileParser !!!");
        logger.error("An error occurred", e);
      }
    }
  }


  @Override
  @Transactional
  public void deleteContact(Long id) {
    Contact contact = contactRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Contact not found: " + id));

    Long contactId = contact.getId();
    Long summaryId = contact.getSummary() != null ? contact.getSummary().getId() : null;
    Long employeeId = contact.getEmployee() != null ? contact.getEmployee().getId() : null;

    assertContactIsNotInvestor(summaryId);

    iContactDynamicLinkService.deleteContactDynamicLinks(contactId);
    if (employeeId != null) {
      activateAuditForEmployedBy(employeeId);
    }


    // Remove contact email data and related links.
    List<ContactEmail> contactEmails = contactEmailRepository.findAllByContact_Id(contactId);
    List<Long> contactEmailIds = contactEmails.stream()
            .map(ContactEmail::getId)
            .toList();
    if (!contactEmailIds.isEmpty()) {
      contactEmailRepository.deleteByContactEmailIds(contactEmailIds);
      contactEmailRepository.deleteAllById(contactEmailIds);
    }
    // Remove contact references from join tables.
    contactRepository.deleteContactIntroducer(contactId);
    contactRepository.deleteCompanyContactsByContactId(contactId);
    contactRepository.deleteCompanyOpportunityContactsByContactId(contactId);
    contactRepository.deleteTaskFormCompanyFieldsContactsByContactId(contactId);
    relationRepository.deleteByName_Id(contactId);
    activityRepository.deleteExternalParticipant(contactId);
    ficheEsgRepository.deleteContact(contactId);
    fundRaisingRepository.deleteContact(contactId);
    fundMeetingRepository.deleteRelatedTo(contactId);
    meetingRepository.deleteRelatedTo(summaryId);
    locationRepository.deleteContactLocation(contactId);

    // Keep documents, only dissociate them from the contact.
    List<Long> kycContactIds = documentRepository.selectWhereEquals(
            "kycContact.id",
            Long.class,
            "kycContact.contact.id",
            contactId
    );
    documentRepository.nullifyWhereFkIn("kycContact", kycContactIds);
    documentRepository.nullifyWhereFkEquals("contact", contactId);
    edmService.dissociateDocumentRelatedToByAESId(contactId);

    shareholdingSimpleParameterRepository.updateOnAEDelete(contactId);
    shareholdingCapitalIncreaseParameterRepository.updateOnAEDelete(contactId);
    entityChangeLogEventRepository.deleteByEntityId(contactId);
    stakeholderRepository.deleteAll(
            stakeholderRepository.findAllByStakeholderInfo_Id(contactId)
    );
    complianceAlertService.deleteComplianceAlert(contactId, AfricinvestEntityEnumType.CONTACT);
    contactRepository.deleteUsersFollowedByContactId(contactId);
    contactRepository.deleteMailJobMassMailInfoLinksByContactId(contactId);
    contactRepository.deleteMassMailInfoByContactId(contactId);
    conflictedOutlookContactRepository.deleteByIdenticalContact_Id(contactId);
    contactRepository.updateDealSourceName(contactId);
    activityRepository.deleteRelatedTo(summaryId);

    deleteContactAfricinvestEntity(contact, summaryId);
  }

  private void assertContactIsNotInvestor(Long summaryId) {
    if (summaryId != null && investorRepository.verifyInvestorEntityExistence(summaryId) > 0) {
      throw new IllegalStateException(
              "Contact cannot be deleted because it is linked to an Investor."
      );
    }
  }

  private void deleteContactAfricinvestEntity(Contact contact, Long summaryId) {
    conflictedOutlookContactRepository.deleteByAfricaInvestEntity(contact.getId());
    if (summaryId != null) {
      documentRepository.deleteRelatedToBySummaryId(summaryId);
      followUpRepository.deleteRelatedToBySummaryId(summaryId);
      africinvestEntitySummaryRepository.deleteById(summaryId);
    }
    contactRepository.delete(contact);
  }

  public KycContactDto saveKycContact(KycContactDto kycContactDto) {
    List<Document> previousDocuments = new ArrayList<>();
    KycContact result = contactMapper.kycContactDtoToKycContact(kycContactDto);
    Contact contact = contactRepository.findById(kycContactDto.getContact()).orElse(null);
    if (contact != null) {
      contact.setAuditRelated(!contact.getAuditRelated());
      contactRepository.save(contact);
    }
    // Save Submitted Form :
    if (kycContactDto.getSubmittedForm() != null) {
      SubmittedForm submittedForm =
          submittedFormService.saveSubmittedFormWithoutConversion(kycContactDto.getSubmittedForm());
      result.setSubmittedForm(submittedForm);
    }
    result.setContact(contactRepository.findById(kycContactDto.getContact()).orElse(null));
    if (kycContactDto.getId() != null) {
      previousDocuments = kycContactRepository.findById(kycContactDto.getId()).get().getDocuments();
    }
    List<Document> docs = kycContactDto.getDocuments().stream().map(documentMapper::documentDtoToDocument).collect(Collectors.toList());
    previousDocuments.removeAll(docs);
    for (Document doc : previousDocuments) {
      doc.setKycContact(null);
    }
    KycContact kyc = kycContactRepository.save(result);
    for (Document doc : docs) {
      doc = documentService.removeStagingTagFromDocument(doc);
      doc.setKycContact(kyc);
      documentRepository.save(doc);
    }
    return contactMapper.kycContactToKycContactDto(kyc);
  }

  @Override
  public ContactGridDto getContactRevision(Contact contact) {
    ContactGridDto dto = new ContactGridDto();
    dto.setId(contact.getId());
    return dto;
  }

  @Override
  public void activateAuditForEmployedBy(Long id) {
    AfricinvestEntitySummary africinvestEntitySummary =
        africinvestEntitySummaryRepository.findById(id).get();
    if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
      if (africinvestEntitySummary.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
        Investor investor = investorRepository.findById(id).orElse(null);
        if (investor != null) {
          investor.setAuditField(!investor.getAuditField());
          investorRepository.save(investor);
        }
      } else if (africinvestEntitySummary
          .getCategory()
          .equals(AfricinvestEntityCategoryEnum.DEAL)) {
        List<Deal> deals = dealRepository.findByCompanyId(id);
        for (Deal deal : deals) {
          deal.setAuditField(!deal.isAuditField());
          dealRepository.save(deal);
        }
        Company company = companyRepository.findById(id).get();
        company.setAuditField(!company.getAuditField());
        companyRepository.save(company);
      }
      if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.INVESTOR)
          && !africinvestEntitySummary
          .getSubType()
          .equals(AfricinvestEntityEnumType.VEHICLE.toString())) {
        Investor investor = investorRepository.findById(id).get();
        investor.setAuditField(!investor.getAuditField());
        investorRepository.save(investor);
      } else if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.INVESTOR) && africinvestEntitySummary.getSubType()
          .equals(AfricinvestEntityEnumType.VEHICLE.toString())) {
        InvestorVehicle investorVehicle = investorVehicleRepository.findById(id).get();
        investorVehicle.setAuditField(!investorVehicle.getAuditField());
        investorVehicleRepository.save(investorVehicle);
      } else if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        List<Deal> deals = dealRepository.findByCompanyId(id);
        for (Deal deal : deals) {
          deal.setAuditField(!deal.isAuditField());
          dealRepository.save(deal);
        }
        Company company = companyRepository.findById(id).get();
        company.setAuditField(!company.getAuditField());
        companyRepository.save(company);
      }
    }
  }

  @Override
  public List<ContactMassMailDto> getContactsForMassMailById(List<Long> ids) {
    List<ContactMassMailDto> results = new ArrayList<>();
    if (!ids.isEmpty()) {
      List<Contact> contacts;
      contacts = contactRepository.findAllByIdIn(ids);
      for (Contact contact : contacts) {
        results.add(contactMapper.toContactMassMailDto(contact));
      }
    }
    return results;
  }

  @Override
  public ContactMassMailDto getContactForMassMailById(Long id) {
    Contact contact = contactRepository.findById(id).orElse(null);
    return contactMapper.toContactMassMailDto(contact);
  }


}
