package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ContactExtraDetails;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.domain.parameter.EntityChangeLogEvent;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.repository.parameter.EntityChangeLogEventRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.service.Commons.ITagService;
import com.africinvest.erp.service.Crm.IContactSaveService;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class ContactSaveService implements IContactSaveService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ContactRepository contactRepository;
  private final ActivityRepository activityRepository;
  private final RelationRepository relationRepository;
  private final TagRepository tagRepository;
  @Lazy
  private final ActivityMapper activityMapper;
  private final DocumentRepository documentRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ContactInfoRepository contactInfoRepository;
  private final EntityChangeLogEventRepository entityChangeLogEventRepository;
  private final AddressRepository addressRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final ISubmittedFormService submittedFormService;
  private final ParameterRepository parameterRepository;
  private final ContactMapper contactMapper;
  private final ContactRelationMapper contactRelationMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ContactInfoMapper contactInfoMapper;
  private final LocationMapper locationMapper;
  private final AddressMapper addressMapper;
  private final MailReceiverRepository mailReceiverRepository;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IDocumentService documentService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final IContactService contactService;
  private final ITagService tagService;

  private static boolean isNotEmptyAddress(AddressDto addressDto) {
    return addressDto.getAddress() != null
        || addressDto.getType() != null
        || addressDto.getCity() != null
        || addressDto.getCountry() != null
        || addressDto.getState() != null
        || addressDto.getZipCode() != null;
  }

  @Transactional
  @Override
  public ContactDto saveContact(ContactDto contact)
      throws AfricinvestEntitySummaryNotFoundException {
    MailReceiver mailReceiver;
    Contact contactToBeSaved = contactMapper.contactDtoToContact(contact);
    Investor relatedInvestor = getRelatedInvestor(contactToBeSaved);
    if (contact.getEmployedBy() != null) {
      contactService.activateAuditForEmployedBy(contact.getEmployedBy().getId());
    }
    addOldContactInfo(contact, contactToBeSaved);

    Contact storedContact = null;
    if (contact.getId() != null) {
      storedContact = contactRepository.findById(contact.getId()).get();
      contactToBeSaved.setCreationDate(storedContact.getCreationDate());
      contactToBeSaved.setAuditRelated(!storedContact.getAuditRelated());

      try {
        handleContactChangeEvent(contact.getId());
      } catch (JsonProcessingException e) {
        logger.error("An error occurred", e);
      }
      iContactDynamicLinkService.updateIntroducerLinks(storedContact, contactToBeSaved);
      iContactDynamicLinkService.updateOwnerLinks(storedContact, contactToBeSaved);
    }
    if (contactToBeSaved.getJob() != null) {
      contactToBeSaved.setJob(parameterRepository.save(contactToBeSaved.getJob()));
    }
    contactToBeSaved.setSubmittedForm(saveContactCustomFields(contact.getSubmittedForm()));
    contactToBeSaved = saveContactInfo(contactToBeSaved, contact.getDeletedInfos());
    List<Address> oldAddresses =
        storedContact != null ? storedContact.getAddresses() : new ArrayList<>();
    saveContactAddress(contactToBeSaved, contact.getAddresses(), oldAddresses, relatedInvestor);
    contactToBeSaved = saveContactTags(contactToBeSaved, contact.getTags());

    List<ContactInfo> contactInfoToBeSaved = contactToBeSaved.getInfo();
    contactInfoToBeSaved = (List<ContactInfo>) contactInfoRepository.saveAll(contactInfoToBeSaved);
    contactToBeSaved.setInfo(contactInfoToBeSaved);
    Contact savedContact = contactRepository.save(contactToBeSaved);

    saveContactDocuments(contact, contactToBeSaved, savedContact);

    contactToBeSaved = saveContactRelations(contactToBeSaved, contact.getRelations(), savedContact);
    contactToBeSaved.getActivities().addAll(saveContactActivities(contact.getActivities(), savedContact));
    contactToBeSaved.getIntroducers().clear();
    contactToBeSaved.getIntroducers()
        .addAll(contact.getIntroducers().stream().map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity).toList());
    contactToBeSaved.getCountries().clear();
    contactToBeSaved.getCountries()
        .addAll(contact.getCountries().stream().map(locationMapper::locationDtoToLocation).collect(Collectors.toList()));
    if (contactToBeSaved.getCategory() == null) {
      contactToBeSaved.setCategory(AfricinvestEntityCategoryEnum.OTHER);
    }

    this.updateContactPictures(contactToBeSaved,contact);
    savedContact = contactRepository.save(contactToBeSaved);
    saveContactSummary(savedContact);
    if (savedContact.getCategory() != null
        && savedContact.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)
        && relatedInvestor != null) {
      updateInvestorByContact(savedContact, relatedInvestor);
      updateInvestorAESummary(savedContact, relatedInvestor);
    }
    if (contact.getId() == null) {
      mailReceiver = new MailReceiver(savedContact);
      mailReceiverRepository.save(mailReceiver);
    }

    ContactDto contactDto = contactMapper.contactToContactDto(savedContact);
    setContactInfo(savedContact, contactDto);
    iContactDynamicLinkService.saveContactDynamicLinks(savedContact);
    iContactDynamicLinkService.saveContactIntroducersDynamicLink(savedContact);
    iContactDynamicLinkService.saveContactOwnerDynamicLink(savedContact);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.CONTACT, savedContact.getId());
    return contactDto;
  }

  public void addOldContactInfo(ContactDto contact, Contact contactToBeSaved) {
    if (contactToBeSaved.getId() != null
        && contact.isExclusiveMail()
        && !contactService.isVisibleForLoggedUser(ContactInfoEnum.EMAIL)) {
      addExistingContactEmail(contact, contactToBeSaved);
    }

    if (contactToBeSaved.getId() != null
        && contact.isExclusivePhone()
        && !contactService.isVisibleForLoggedUser(ContactInfoEnum.PHONE)) {
      addExistingContactPhone(contact, contactToBeSaved);
    }
  }

  public Investor getRelatedInvestor(Contact contactToBeSaved) {
    if (contactToBeSaved.getCategory() != null
        && contactToBeSaved.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)
        && contactToBeSaved.getId() != null) {
      return investorRepository.findByInvestorEntityId(contactToBeSaved.getId());
    }
    return null;
  }

  public void saveContactSummary(Contact savedContact) {
    AfricinvestEntitySummary contactSummary =
        new AfricinvestEntitySummary(
            savedContact.getId(),
            savedContact.getCategory(),
            savedContact.getFullName(),
            AfricinvestEntityEnumType.CONTACT,
            "Contact",
            savedContact);
    contactSummary.setExtraDetails(new ContactExtraDetails(savedContact));
    africinvestEntitySummaryRepository.save(contactSummary);
  }

  public void saveContactDocuments(ContactDto contact, Contact contactToBeSaved, Contact savedContact) {
    List<Document> kycDocuments = new ArrayList<>();
    List<Long> docIds = new ArrayList<>();
    if (contactToBeSaved.getKyc() != null) {
      for (Document doc : contactToBeSaved.getKyc().getDocuments()) {
        docIds.add(doc.getId());
        kycDocuments.add(doc);
      }
    }
    if (contactToBeSaved.getKyc() != null) {
      for (Document doc : contactToBeSaved.getKyc().getDocuments()) {
        if (!docIds.contains(doc.getId()) && !contact.getDeletedDocs().contains(doc.getId())) {
          kycDocuments.add(doc);
        }
      }
    }
    for (Document doc : kycDocuments) {
      doc.setKycContact(savedContact.getKyc());
      documentRepository.save(doc);
    }
    removeDeletedDocuments(contact.getDeletedDocs());
  }

  public void addExistingContactPhone(ContactDto contact, Contact contactToBeSaved) {
    contactToBeSaved
        .getInfo()
        .removeIf(contactInfo -> contactInfo.getInfoType().equals(ContactInfoEnum.PHONE));

    List<ContactInfoDto> phonesTobeSaved =
        contact.getInfos().stream()
            .filter(information -> information.getInfoType() == ContactInfoEnum.EMAIL)
            .collect(Collectors.toList());

    List<ContactInfo> existingPhoneInfos =
        contactRepository.findById(contactToBeSaved.getId()).get().getInfo().stream()
            .filter(info -> info.getInfoType().equals(ContactInfoEnum.PHONE))
            .toList();

    phonesTobeSaved.stream()
        .filter(
            obj2 ->
                existingPhoneInfos.stream().noneMatch(obj1 -> obj1.getValue() == obj2.getValue()))
        .collect(Collectors.toList());

    contactToBeSaved.getInfo().addAll(existingPhoneInfos);
  }

  public void addExistingContactEmail(ContactDto contact, Contact contactToBeSaved) {
    contactToBeSaved
        .getInfo()
        .removeIf(contactInfo -> contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL));

    List<ContactInfoDto> emailTobeSaved =
        contact.getInfos().stream()
            .filter(information -> information.getInfoType() == ContactInfoEnum.EMAIL)
            .collect(Collectors.toList());

    List<ContactInfo> existingEmailsInfos =
        contactRepository.findById(contactToBeSaved.getId()).get().getInfo().stream()
            .filter(info -> info.getInfoType().equals(ContactInfoEnum.EMAIL))
            .toList();

    emailTobeSaved.stream()
        .filter(
            obj2 ->
                existingEmailsInfos.stream()
                    .noneMatch(obj1 -> obj1.getValue() == obj2.getValue()))
        .collect(Collectors.toList());
    contactToBeSaved
        .getInfo()
        .addAll(contactInfoMapper.contactInfoDtoListToContactInfoList(emailTobeSaved));
  }

  private void updateContactPictures(Contact contact, ContactDto dto) {
    if (dto.getProfilePicture() != null) {
    Document doc =  documentService.removeStagingTagFromDocument(dto.getProfilePicture());
      contact.setProfilePicture(doc);
    }
    if (contact.getBusinessCard() != null) {
      documentService.removeStagingTagFromDocument(contact.getBusinessCard());
    }
  }


  private void updateInvestorByContact(Contact contact, Investor investor) {
    investorRepository.save(investor);
  }

  private void updateInvestorAESummary(Contact contact, Investor investor)
      throws AfricinvestEntitySummaryNotFoundException {
    AfricinvestEntitySummary investorSummary =
        africinvestEntitySummaryRepository.findById(investor.getId()).orElse(null);
    if (investorSummary != null) {
      investorSummary.setName(contact.getFullName());
      saveRelatedVehiclesSummaries(investor, investorSummary);
    } else {
      throw new AfricinvestEntitySummaryNotFoundException();
    }
  }

  private void saveRelatedVehiclesSummaries(
      Investor savedInvestor, AfricinvestEntitySummary investorSummary) {
    List<InvestorVehicle> vehicles =
        investorVehicleRepository.findVehiclesByInvestor(savedInvestor.getId());
    List<AfricinvestEntitySummary> vehiclesSummaries = new ArrayList<>();
    vehicles.forEach(v -> vehiclesSummaries.add(getInvestorVehicleAESummary(v, investorSummary)));
    africinvestEntitySummaryRepository.saveAll(vehiclesSummaries);
  }

  private AfricinvestEntitySummary getInvestorVehicleAESummary(
      InvestorVehicle investorVehicle, AfricinvestEntitySummary investorSummary) {
    return new AfricinvestEntitySummaryBuilder()
        .setId(investorVehicle.getId())
        .setName(investorSummary.getName() + "-" + investorVehicle.getName())
        .setType(AfricinvestEntityEnumType.INVESTOR)
        .setSubType(AfricinvestEntityEnumType.VEHICLE.toString())
        .setAfricinvestEntity(investorVehicle)
        .createAfricinvestEntitySummary();
  }

  public Contact saveContactRelations(
      Contact contactToBeSaved, List<RelationDto> relations, Contact relationOwner) {
    contactToBeSaved.getRelations().clear();
    Iterator<RelationDto> relationIterator = relations.iterator();
    Relation currentRelation;
    while (relationIterator.hasNext()) {
      currentRelation = contactRelationMapper.relationDtoToRelation(relationIterator.next());
      currentRelation.setRelationOwner(relationOwner);
      contactToBeSaved.getRelations().add(currentRelation);
    }
    relationRepository.saveAll(contactToBeSaved.getRelations());
    return contactToBeSaved;
  }

  public SubmittedForm saveContactCustomFields(SubmittedFormDto submittedFormDto) {
    SubmittedForm submittedForm = null;
    if (submittedFormDto != null) {
      submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(submittedFormDto);
    }
    return submittedForm;
  }

  public List<Activity> saveContactActivities(List<ActivityDto> activities, Contact savedContact) {
    Iterator<ActivityDto> activityIterator = activities.iterator();
    Activity currentActivity;
    Activity retrivedActivity;
    ActivityDto activityDto;
    List<Activity> activitiesToBeSaved = new ArrayList<>();
    while (activityIterator.hasNext()) {
      activityDto = activityIterator.next();
      currentActivity = activityMapper.activityDtoToActivity(activityDto);
      if (activityDto.getId() != null) {
        retrivedActivity = activityRepository.findById(activityDto.getId()).orElse(null);
        currentActivity.setCreationDate(retrivedActivity.getCreationDate());
      } else {
        currentActivity.setCreationDate(new Date());
      }

      if (currentActivity.getRelatedTo() != null) {
        Set<AfricinvestEntitySummary> relatedToList = new HashSet<>();
        List<Tag> tagList = new ArrayList<>();
        for (AfricinvestEntityDto africinvestEntityDto : activityDto.getRelatedTo()) {
          if (africinvestEntityDto.getId() == null) {
            tagList.add(new Tag(africinvestEntityDto.getName()));
          } else {
            relatedToList.add(
                africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(
                    africinvestEntityDto));
          }

          relatedToList.addAll(tagService.saveTags(tagList));
          currentActivity.setRelatedTo(relatedToList);
        }
      }
      if (activityDto.getExternalParticipants() != null) {
        List<Contact> extParticipantsList = new ArrayList<>();
        Contact extParticipant;
        for (ContactNameDto participantDto : activityDto.getExternalParticipants()) {
          extParticipant = contactMapper.contactNameDtoToContact(participantDto);
          Contact participant = contactRepository.findById(participantDto.getId()).orElse(null);
          extParticipant.setEmployee(participant != null ? participant.getEmployee() : null);

          extParticipantsList.add(extParticipant);
        }
        if (extParticipantsList.stream()
            .noneMatch(participant -> participant.getId().equals(savedContact.getId()))) {
          extParticipantsList.add(savedContact);
        }
        currentActivity.setExtParticipants(extParticipantsList);
      }

      if (activityDto.getInternalParticipants() != null) {
        List<AIUser> intParticipantsList = new ArrayList<>();
        AIUser intParticipant;
        for (AIUserDto userDto : activityDto.getInternalParticipants()) {
          intParticipant = new AIUser();
          intParticipant.setId(userDto.getId());
          intParticipantsList.add(intParticipant);
        }
        currentActivity.setIntParticipants(intParticipantsList);
      }
      if (currentActivity.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : activityDto.getDocuments()) {
          document = documentMapper.documentDtoToDocument(documentDto);
          documents.add(document);
        }
        currentActivity.getDocuments().addAll(documents);
      }
      /******************************************************/
      activitiesToBeSaved.add(currentActivity);
    }
    return activityRepository.saveAll(activitiesToBeSaved);
  }

  public Contact saveContactInfo(Contact contactToBeSaved, List<Long> deletedInfos) {
    List<ContactInfo> contactInfoList = contactToBeSaved.getInfo();
    List<ContactInfo> savedContactInfos =
        (List<ContactInfo>) contactInfoRepository.saveAll(contactInfoList);
    contactToBeSaved.setInfo(savedContactInfos);
    contactToBeSaved.setMainPhone(null);
    contactToBeSaved.setMainMail(null);
    for (ContactInfo info : savedContactInfos) {
      if (info.isMain()) {
        if (info.getInfoType() == ContactInfoEnum.EMAIL) {
          contactToBeSaved.setMainMail(info.getValue());
        } else if (info.getInfoType() == ContactInfoEnum.PHONE) {
          contactToBeSaved.setMainPhone(info.getValue());
        }
      }
    }
    contactInfoRepository.deleteAllById(deletedInfos);
    return contactToBeSaved;
  }

  public void saveContactAddress(
      Contact contactToBeSaved,
      List<AddressDto> contactAddresses,
      List<Address> oldAddresses,
      Investor investor) {
    saveAddresses(contactToBeSaved, contactAddresses, investor);
    deleteUselessAddresses(contactAddresses, oldAddresses);
  }

  @Transactional
  public void handleContactChangeEvent(Long contactId) throws JsonProcessingException {
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    EntityChangeLogEvent contactChangeEvent = new EntityChangeLogEvent();
    Contact contact = contactRepository.findById(contactId).orElse(null);
    ContactDto dto = contactMapper.contactToContactDto(contact);
    if (contact.getKyc() != null && contact.getKyc().getDocuments() != null) {
      for (Document doc : contact.getKyc().getDocuments()) {
        if (doc.isExclusive() ? contactService.isVisibleDocumentForLoggedUser() : true) {
          dto.getKyc().getDocuments().add(documentMapper.documentToDocumentDto(doc));
        }
      }
    }
    String original = mapper.writeValueAsString(dto);
    contactChangeEvent.setEntityId(contactId);
    contactChangeEvent.setEntityType(EntityTypeEnum.CONTACT);
    contactChangeEvent.setModficationDate(new Date());
    contactChangeEvent.setStatus(EntityChangeLogStatusEnum.NOT_PROCESSED);
    contactChangeEvent.setOriginalEntity(original);
    entityChangeLogEventRepository.save(contactChangeEvent);
  }

  private void removeDeletedDocuments(List<Long> deletedDocs) {
    List<Document> deletedDocuments = new ArrayList<>();
    for (Long docId : deletedDocs) {
      Document doc = documentRepository.findById(docId).orElse(null);
      doc.setKycContact(null);
      deletedDocuments.add(doc);
    }
    documentRepository.saveAll(deletedDocuments);
  }

  private void saveAddresses(
      Contact contactToBeSaved, List<AddressDto> contactAddresses, Investor investor) {
    List<Address> addressesToBeSaved = new ArrayList<>();
    if (!contactAddresses.isEmpty()) {
      contactAddresses.forEach(
          contactAddress -> {
            if (isNotEmptyAddress(contactAddress)) {
              Address address = addressMapper.addressDtoToAddress(contactAddress);
              address.setContact(contactToBeSaved);
              if (contactToBeSaved.getCategory() != null
                  && contactToBeSaved
                  .getCategory()
                  .equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
                address.setInvestor(investor);
              }
              addressesToBeSaved.add(address);
            }
          });
      addressRepository.saveAll(addressesToBeSaved);

    } else {
      if (investor != null && !investor.getAddresses().isEmpty()) {
        investor.getAddresses().forEach(address -> address.setContact(contactToBeSaved));
        addressRepository.saveAll(investor.getAddresses());
      }
    }
  }

  private void deleteUselessAddresses(List<AddressDto> addresses, List<Address> oldAddresses) {
    List<Long> investorAddressesIds = addresses.stream().map(AddressDto::getId).toList();
    List<Address> addressesToDelete =
        new ArrayList<>(
            oldAddresses.stream()
                .filter(oldAddress -> !investorAddressesIds.contains(oldAddress.getId()))
                .toList());
    addressRepository.deleteAll(addressesToDelete);
  }

  public Contact saveContactTags(Contact contactToBeSaved, List<AfricinvestEntityDto> tagsDto) {
    List<Tag> tags = new ArrayList<>();

    for (AfricinvestEntityDto tag : tagsDto) {
      if (tag.getId() == null) {
        tags.add(new Tag(tag.getName()));
      } else {
        tags.add(tagRepository.findById(tag.getId()).orElse(null));
      }

      Iterable<Tag> savedTags = tagRepository.saveAll(tags);
      Set<AfricinvestEntitySummary> tagSummaryList = new HashSet<>();
      AfricinvestEntitySummary tagSummary;
      for (Tag tg : savedTags) {
        tagSummary =
            new AfricinvestEntitySummary(
                tg.getId(), tg.getValue(), AfricinvestEntityEnumType.TAG, "TAG");
        tagSummary.setAfricinvestEntity(tg);
        tagSummaryList.add(tagSummary);
      }
      contactToBeSaved.setTags(tagSummaryList);
      africinvestEntitySummaryRepository.saveAll(tagSummaryList);
    }
    return contactToBeSaved;
  }

  public void setContactInfo(Contact savedContact, ContactDto contactDto) {
    if (savedContact.getInfo() != null) {
      for (ContactInfo info : savedContact.getInfo()) {
        if (info.getInfoType() != null
            && info.getInfoType().compareTo(ContactInfoEnum.EMAIL) == 0) {
          if (!info.isExclusive() || contactService.isVisibleForLoggedUser(ContactInfoEnum.EMAIL)) {
            contactDto.getInfos().add(contactInfoMapper.contactInfoToContactInfoDto(info));
          }
          if (info.isExclusive()) {
            contactDto.setHasPrivateEmail(true);
          }
          if (info.isMain()) {
            contactDto.setHasMainEmail(true);
          }
        } else {
          if (!info.isExclusive() || contactService.isVisibleForLoggedUser(ContactInfoEnum.PHONE)) {
            contactDto.getInfos().add(contactInfoMapper.contactInfoToContactInfoDto(info));
          }
          if (info.isExclusive()) {
            contactDto.setHasPrivatePhone(true);
          }
          if (info.isMain()) {
            contactDto.setHasMainPhone(true);
          }
        }
      }
    }
  }


}
