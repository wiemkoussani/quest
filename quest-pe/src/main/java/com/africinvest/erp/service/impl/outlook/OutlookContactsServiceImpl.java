package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.OutlookContactFilterParametersDto;
import com.africinvest.erp.dto.commons.OutlookContactParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.outlook.IOutlookContactsService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutlookContactsServiceImpl implements IOutlookContactsService {

  public static final int PAGE_SIZE = 20;
  public static final int FIVE_PAGE_SIZE = 5;
  public static final int ITEMS_PER_PAGE = 20;

  private final AIUserRepository aiUserRepository;
  private final IParameterService paramService;
  private final IContactParameterService contactParameterService;
  private final ContactRepository contactRepository;
  private final IContactSearchService contactSearchService;
  private final ActivityRepository activityRepository;
  private final ActivityMapper activityMapper;
  private final ContactInfoRepository contactInfoRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final AddressRepository addressRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ContactMapper contactMapper;
  private final ContactOutlookMapper contactOutlookMapper;
  private final ContactInfoMapper contactInfoMapper;
  private final AddressMapper addressMapper;
  private final ParameterMapper parameterMapper;
  private final OutlookUtilsService outlookUtilsService;
  private final IParameterTypesService parameterTypesService;


  @Transactional
  public OutlookContactParametersDto getContactParameters() {
    OutlookContactParametersDto contactParametersDto = new OutlookContactParametersDto();
    contactParametersDto.setTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_TYPE));
    contactParametersDto.setEmployedByList(getCompanies());
    contactParametersDto.setAddressTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ADDRESS_TYPE));
    contactParametersDto.setEmailTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.EMAIL_TYPE));
    contactParametersDto.setPhoneTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.PHONE_NUMBER_TYPE));
    contactParametersDto.setRegions(paramService.getRegions());
    contactParametersDto.setJobTitles(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_JOB));
    return contactParametersDto;
  }

  @Override
  @Transactional
  public OutlookContactDto saveContact(OutlookContactDto contact) {
    Contact toSaveContact = new Contact();
    List<Address> addresses = new ArrayList<>();
    List<Address> savedAddresses = new ArrayList<>();
    if (contact.getFirstName() != null) {
      toSaveContact.setFirstName(contact.getFirstName());
    }
    if (contact.getLastName() != null) {
      toSaveContact.setLastName(contact.getLastName());
    }
    contact.setConflicted(false);
    List<ContactInfo> contactInfos = new ArrayList<>();
    if (contact.getEmployedBy() != null) {
      toSaveContact.setEmployee(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(contact.getEmployedBy()));
      toSaveContact.setEmployerShortcut(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(contact.getEmployedBy()));
    }
//    if (contact.getTelephones() != null) {
//      contact.getTelephones()
//          .forEach(phone -> contactInfos.add(contactInfoRepository.save(contactInfoMapper.ContactInfoDtoToContactInfo(phone))));
//    }
//    if (contact.getEmails() != null) {
//      contact.getEmails()
//          .forEach(email -> contactInfos.add(contactInfoRepository.save(contactInfoMapper.ContactInfoDtoToContactInfo(email))));
//    }
    if (contact.getInfos() != null) {
      toSaveContact.setInfo(contactInfoMapper.contactInfoDtoListToContactInfoList(contact.getInfos()));
    }
    if (contact.getMainMail() != null) {
      toSaveContact.setMainMail(contact.getMainMail());
    }
    if (contact.getMainPhone() != null) {
      toSaveContact.setMainPhone(contact.getMainPhone());
    }

    if (contact.getJobTitle() != null) {
      toSaveContact.setJob(parameterMapper.parameterDtoToParameter(contact.getJobTitle()));
    }
    if (contact.getAddress() != null) {
      toSaveContact.setAddress(contact.getAddress());
    }
    toSaveContact.setCreationDate(new Date());
    if (contact.getOtherJobTitle() != null) {
      toSaveContact.setJobTitle(contact.getOtherJobTitle());
    }
    Contact savedContact = contactRepository.save(toSaveContact);
    contact.setId(savedContact.getId());
    if (contact.getAddresses() != null) {
      contact.getAddresses().forEach(addressDto -> addresses.add(
          addressMapper.addressDtoToAddress(addressDto)));
      savedAddresses = addressRepository.saveAll(addresses);
    }
    savedAddresses.forEach(address -> {
      address.setContact(savedContact);
    });
    savedContact.setAddresses(savedAddresses);
    contactRepository.save(savedContact);

    AfricinvestEntitySummary contactSummary = new AfricinvestEntitySummary(savedContact.getId(),
        savedContact.getFullName(), AfricinvestEntityEnumType.CONTACT, "Contact");
    contactSummary.setAfricinvestEntity(savedContact);
    africinvestEntitySummaryRepository.save(contactSummary);
    return contact;

  }


  /**** Advanced search ****/
  @Override
  @Transactional
  public ResultListWrapper<ContactGridDto> getContactsByPage(int pageNumber, String username,
      ContactFilterDto filter) {
    AIUser user = aiUserRepository.findByLogin(username);
    SpecificationConfig specificationConfig = new SpecificationConfig("creationDate", "ASC", "",
        "");
    return contactSearchService.getContactPageOutlook(filter, PageRequest.of(pageNumber - 1, PAGE_SIZE),
        specificationConfig, user);
  }


  @Override
  @Transactional
  public OutlookContactFilterParametersDto getContactFilterParameters() {
    OutlookContactFilterParametersDto outlookContactFilterParameters = new OutlookContactFilterParametersDto();
    outlookContactFilterParameters.setTypes(
        contactParameterService.getcontactFilterParameters().getTypes());
    outlookContactFilterParameters.setRegionsAndCountries(paramService.getRegions());
    outlookContactFilterParameters.setEmployedByList(getCompanies());
    outlookContactFilterParameters.setJobTitles(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_JOB));
    outlookContactFilterParameters.setRelatedTo(outlookUtilsService.getRelatedToList());
    return outlookContactFilterParameters;
  }

  @Override
  @Transactional
  public ResultListWrapper<ContactGridDto> getFilteredContacts(ContactFilterDto filter,
      int pageNumber) {
    return contactSearchService.getFilteredContacts(filter, pageNumber, ITEMS_PER_PAGE);
  }

  /*** Other functions ***/
  private List<AfricinvestEntityDto> getCompanies() {
    List<AfricinvestEntityDto> employedByList = new ArrayList<>();
    List<AfricinvestEntityEnumType> types = new ArrayList<>(
        List.of(AfricinvestEntityEnumType.COMPANY));
    List<AfricinvestEntitySummary> entities = africinvestEntitySummaryRepository.findByTypeInAndActiveTrue(
        types);
    for (AfricinvestEntitySummary entity : entities) {
      if (entity.getCategory() != null) {
        employedByList.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(entity));
      }
    }
    return employedByList;
  }


  @Override
  @Transactional
  public ResultListWrapper<ActivityDto> getContactActivities(Long contactId, int pageNumber) {
    Page<Activity> activities = activityRepository.getContactActivities(contactId,
        PageRequest.of(pageNumber - 1, FIVE_PAGE_SIZE));
    List<ActivityDto> activitiesDto = new ArrayList<>();
    for (Activity activity : activities) {
      activitiesDto.add(activityMapper.activityToActivityDto(activity, true));
    }
    return new ResultListWrapper<>(activityRepository.ContactActivitiesCount(contactId),
        activitiesDto);
  }

  @Override
  public OutlookContactDto toOutlookContactDto(ConflictedOutlookContact cont) {

    return contactOutlookMapper.conflictedOutlookContactToOutlookContactDto(cont);
  }

  @Override
  public ContactNameDto getContactByEmail(String email) {
    ContactInfo contactInfo = null;
    List<ContactInfo> emails = contactInfoRepository.findByInfoType(ContactInfoEnum.EMAIL);
    for (ContactInfo info : emails) {
      if (info.getValue().equals(email)) {
        contactInfo = info;
        break;
      }
    }
    if (contactInfo != null) {
      return contactMapper.contactToContactNameDto(contactRepository.findByInfo(contactInfo));
    } else {
      return null;
    }
  }

  public List<String> getContactEmails() {
    List<String> emails = new ArrayList<>();
    List<ContactInfo> infos = contactInfoRepository.findByInfoType(ContactInfoEnum.EMAIL);
    for (ContactInfo email : infos) {
      emails.add(email.getValue());
    }
    return emails;
  }
}
