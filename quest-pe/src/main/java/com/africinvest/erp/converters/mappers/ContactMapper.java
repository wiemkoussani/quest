package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.contact.*;
import com.africinvest.erp.agentic.model.investor.ContactInvestorModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.views.ContactView;
import com.africinvest.erp.views.ContactView.AfricinvestEntitySummaryView;
import com.africinvest.erp.views.ContactView.AfricinvestEntityView;
import com.africinvest.erp.views.ContactView.ContactInfoView;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import io.micrometer.common.util.StringUtils;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        ParameterMapper.class,
        CommonMapperService.class,
        ContactRelationMapper.class,
        AfricinvestEntityMapper.class,
        LocationMapper.class,
        ActivityMapper.class,
        DocumentMapper.class,
        SubmittedFormMapper.class,
        AddressMapper.class,
        ContactInfoMapper.class,
        StaticCategoryMapper.class,
        DealCompanyParametersMapper.class
    })
public abstract class ContactMapper {

  protected final static String HIDE_DOCUMENT_OPERATION = "hideprotectedDocument";

  @Autowired
  protected ContactInfoRepository contactInfoRepository;
  @Autowired
  protected DocumentRepository documentRepository;
  @Autowired
  protected AddressRepository addressRepository;
  @Autowired
  protected OperationRepository operationRepository;
  @Autowired
  protected RoleRepository roleRepository;
  @Autowired
  protected SessionBean sessionBean;
  @Autowired
  protected ContactInfoMapper contactInfoMapper;


  @Transactional
  @Mapping(target = "type", source = "employerShortcut.subType")
  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "employedBy", source = "employerShortcut")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "infos", source = "info")
  @Mapping(target = "otherJobTitle", source = "contact", qualifiedByName = "getOtherJobTitle")
  @Mapping(target = "documents", ignore = true)
  public abstract ContactDto contactToContactDto(Contact contact);

  @Transactional
  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "employedBy", source = "employerShortcut")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "activities", ignore = true)
  public abstract ContactOverviewDto contactToContactOverviewDto(Contact contact);


  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "jobTitle", source = "otherJobTitle")
  @Mapping(target = "contactOwnerShortcut", source = "contactOwner")
  @Mapping(target = "employee", source = "employedBy")
  @Mapping(target = "employerShortcut", source = "employedBy")
  @Mapping(target = "job", source = "jobTitle")
  @Mapping(target = "info", source = "infos")
  @Mapping(target = "kyc", ignore = true)
  @Mapping(target = "documents", source = "dto", qualifiedByName = "getDocuments")
  @Mapping(target = "relations", ignore = true)
  @Mapping(target = "addresses", ignore = true)
  @Mapping(target = "tags", ignore = true)
  @Mapping(target = "introducers", ignore = true)
  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "activities", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  public abstract Contact contactDtoToContact(ContactDto dto);


  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "employee", source = "employedBy")
  @Mapping(target = "categories", source = "categories")
  public abstract void contactDtoToContact(@MappingTarget Contact contact, ContactDto dto);


  @Mapping(target = "employedBy", source = "employerShortcut.name")
  @Mapping(target = "name", source = "firstName")
  @Mapping(target = "profilePictureId", source = "profilePicture.id")
  public abstract ContactNameDto contactToContactNameDto(Contact contact);


  public abstract Contact contactNameDtoToContact(ContactNameDto contactName);

  @Mapping(target = "employedBy", source = "employerShortcut.name")
  @Mapping(target = "name", source = "firstName")
  public abstract List<ContactNameDto> contactListToContactNameDtoList(List<Contact> contactList);

  @Mapping(target = "employee", source = "employerShortcut")
  @Mapping(target = "company", source = "employerShortcut.name")
  @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
  @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmail")
  @Mapping(target = "phone", source = "contact", qualifiedByName = "getMainPhone")
  @Mapping(target = "contactOwner", source = "contactOwnerShortcut")
  @Mapping(target = "contactOwnerShortcut", source = "contact", qualifiedByName = "getContactOwnerShortcutNames")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "jobTitleName", source = "contact", qualifiedByName = "getJobTitleName")
  @Mapping(target = "companyId", source = "employerShortcut.id")

  public abstract ContactGridDto contactToContactGridDto(Contact contact);


  @Mapping(target = "employee", source = "employerShortcut")
  @Mapping(target = "company", source = "employerShortcut.name")
  @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
  @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmailProjection")
  @Mapping(target = "phone", source = "contact", qualifiedByName = "getMainPhoneProjection")
  @Mapping(target = "contactOwner", source = "contact", qualifiedByName = "getContactOwnersProjection")
  @Mapping(target = "contactOwnerShortcut", source = "contact", qualifiedByName = "getContactOwnerShortcutNamesProjection")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "jobTitleName", source = "contact", qualifiedByName = "getJobTitleNameProjection")
  @Mapping(target = "companyId", source = "employerShortcut.id")
  public abstract ContactViewDto contactViewToContactViewDto(ContactView contact);


  @Mapping(target = "employee", source = "employerShortcut")
  @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
  @Mapping(target = "email", source = "mainMail")
  @Mapping(target = "phone", source = "mainPhone")
  @Mapping(target = "contactOwner", source = "contactOwnerShortcut")
  @Mapping(target = "contactOwnerShortcut ", ignore = true)
  public abstract ContactGridDto contactGridViewToContactGridDto(ContactGridView contact);


  @Mapping(target = "contact", source = "contact.id")
  @Mapping(target = "pep", source = "isPep")
  public abstract KycContactDto kycContactToKycContactDto(KycContact kycContact);


  @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmail")
  public abstract ContactMassMailDto toContactMassMailDto(Contact contact);


  @Mapping(target = "contact", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "isPep", source = "pep")
  public abstract KycContact kycContactDtoToKycContact(KycContactDto kycContactDto);


  @Transactional
  public boolean isVisibleDocumentForLoggedUser() {
    boolean visible = true;
    AIUser currentUser = sessionBean.getUser();
    Operation operation = operationRepository.findByOperation(HIDE_DOCUMENT_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<GrantedAuthority>();
      operations.addAll(role.getOperations());
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      if (operations.contains(operation) && visible == true) {
        visible = currentRole.getDocumentBlacklist().contains(currentUser);
      }
    }
    return visible;
  }

  @Named("getOtherJobTitle")
  protected String getOtherJobTitle(Contact contact) {
    if (contact.getJobTitle() != null && contact.getJob() != null && contact.getJob().getValue()
        .equals("Other")) {
      return contact.getJobTitle();
    } else {
      return null;
    }
  }

  @Named("getJobTitleName")
  protected String getJobTitleName(Contact contact) {
    if (contact.getJob() != null) {
      if (contact.getJob().getValue().equals("Other")) {
        return contact.getJobTitle();
      } else {
        return contact.getJob().getValue();
      }
    }
    return null;
  }

  @Named("getJobTitleNameProjection")
  protected String getJobTitleNameProjection(ContactView contact) {
    if (contact.getJob() != null) {
      if (contact.getJob().getValue().equals("Other")) {
        return contact.getJobTitle();
      } else {
        return contact.getJob().getValue();
      }
    }
    return null;
  }


  @Named("getDocuments")
  protected List<Document> getDocuments(ContactDto contactDto) {
    if (contactDto.getDocuments() == null) {
      return new ArrayList<>();
    }
    List<Document> documents = new ArrayList<>();
    for (DocumentDto doc : contactDto.getDocuments()) {
      Document document = documentRepository.findById(doc.getId()).orElse(null);
      document.setExclusive(doc.isExclusive());
      documents.add(document);
    }
    return documents;
  }

  protected List<ContactInfo> getEmailFromContactDto(ContactDto contactDto) {
    return contactDto.getInfos().stream()
        .filter(info -> info.getInfoType().equals(ContactInfoEnum.EMAIL)).map(email -> {
          ContactInfo info = contactInfoMapper.ContactInfoDtoToContactInfo(email);
          info.setInfoType(ContactInfoEnum.EMAIL);
          info.setExclusive(contactDto.isExclusiveMail());
          return info;
        }).toList();
  }

  protected List<ContactInfo> getPhonesFromContactDto(ContactDto contactDto) {
    List<ContactInfoDto> telephones = contactDto.getInfos().stream()
        .filter(info -> info.getInfoType().equals(ContactInfoEnum.PHONE)).toList();
    return telephones.stream().map(phone -> {
      ContactInfo info = contactInfoMapper.ContactInfoDtoToContactInfo(phone);
      info.setInfoType(ContactInfoEnum.PHONE);
      info.setExclusive(contactDto.isExclusivePhone());
      return info;
    }).toList();
  }

  @Named("getInfo")
  protected List<ContactInfo> getInfo(ContactDto contactDto) {
    List<ContactInfo> infos = getPhonesFromContactDto(contactDto);
    infos.addAll(getEmailFromContactDto(contactDto));
    return infos;
  }

  @Named("toReadableEntitySubtypeString")
  protected String toReadableEntitySubtypeString(String st) {
    if ("PIPELINE".equals(st)) {
      return "Pipeline";
    } else if ("IN_PORTFOLIO".equals(st)) {
      return "In Portfolio";
    } else {
      return st;
    }
  }

  @Named("getMainEmail")
  protected String getMainEmail(Contact contact) {
    if (contact.getInfo() == null) {
      return null;
    }
    for (ContactInfo contactInfo : contact.getInfo()) {
      if (contactInfo.getInfoType() != null && contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL) && contactInfo.isMain()) {
        return contactInfo.getValue();
      }
    }
    return null;
  }

  @Named("getMainEmailProjection")
  protected String getMainEmailProjection(ContactView contact) {
    if (contact.getInfo() == null) {
      return null;
    }
    for (ContactInfoView contactInfo : contact.getInfo()) {
      if (contactInfo.getInfoType() != null && contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL) && contactInfo.isMain()) {
        return contactInfo.getValue();
      }
    }
    return null;
  }

  @Named("getMainPhone")
  protected String getMainPhone(Contact contact) {
    if (contact.getInfo() == null) {
      return contact.getMainPhone();
    }
    for (ContactInfo contactInfo : contact.getInfo()) {
      if (contactInfo.getInfoType() != null && contactInfo.getInfoType().equals(ContactInfoEnum.PHONE) && contactInfo.isMain()) {
        return contactInfo.getValue();
      }
    }
    return contact.getMainPhone();
  }

  @Named("getMainPhoneProjection")
  protected String getMainPhoneProjection(ContactView contact) {
    if (contact.getInfo() == null) {
      return contact.getMainPhone();
    }
    for (ContactInfoView contactInfo : contact.getInfo()) {
      if (contactInfo.getInfoType() != null && contactInfo.getInfoType().equals(ContactInfoEnum.PHONE) && contactInfo.isMain()) {
        return contactInfo.getValue();
      }
    }
    return contact.getMainPhone();
  }

  @Named("getContactOwnerShortcutNames")
  protected List<String> getContactOwnerShortcutNames(Contact contact) {
    if (contact.getContactOwnerShortcut() == null) {
      return new ArrayList<>();
    }

    return contact.getContactOwnerShortcut().stream().map(AfricinvestEntitySummary::getName)
        .collect(
            Collectors.toList());
  }

  @Named("getContactOwnerShortcutNamesProjection")
  protected Set<String> getContactOwnerShortcutNamesProjection(ContactView contact) {
    if (contact.getContactOwnerShortcut() == null) {
      return Collections.emptySet();
    }

    return contact.getContactOwnerShortcut().stream().map(AfricinvestEntitySummaryView::getName)
        .collect(Collectors.toSet());
  }

  @Named("getContactOwnersProjection")
  protected Set<AfricinvestEntitySummaryView> getContactOwnersProjection(ContactView contact) {
    if (contact.getContactOwner() == null) {
      return new HashSet<>();
    }

    return contact.getContactOwner().stream().map(AfricinvestEntityView::getSummary)
        .collect(Collectors.toSet());
  }

  @Named("getContactOwnerShortcutNamesSet")
  protected Set<String> getContactOwnerShortcutNamesSet(Contact contact) {
    if (contact.getContactOwnerShortcut() == null) {
      return Collections.emptySet();
    }

    return contact.getContactOwnerShortcut().stream().map(AfricinvestEntitySummary::getName)
            .collect(Collectors.toSet());
  }

  @Named("getAddressLines")
  public Set<String> getAddressLines(List<Address> addresses) {
    if (addresses == null || addresses.isEmpty()) {
      return Collections.emptySet();
    }

    return addresses.stream()
            .map(Address::getCountry)
            .filter(Objects::nonNull)
            .map(location -> {
              if (location instanceof Country c) {
                return c.getName();
              }
              return location.getGenericName(); // fallback safety
            })
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.toSet());
  }
  @Named("getTagsNames")
  public Set<String> getTagsNames(Set<AfricinvestEntitySummary> tags) {
    if (tags == null) return Collections.emptySet();
    return tags.stream()
            .map(AfricinvestEntitySummary::getName)
            .collect(Collectors.toSet());
  }
  @Named("getContactOwnerShortcutNames")
  public Set<String> getContactOwnerShortcuts(List<AfricinvestEntitySummary> contactOwnerShortcutNames) {
    if (contactOwnerShortcutNames == null) return Collections.emptySet();
    return contactOwnerShortcutNames.stream()
            .map(AfricinvestEntitySummary::getName)
            .collect(Collectors.toSet());
  }
  @Named("getEmployerShortcutName")
  public String getEmployerShortcutName(AfricinvestEntitySummary shortcut) {
    return shortcut != null ? shortcut.getName() : null;
  }

    @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmail")
    @Mapping(target = "phone", source = "contact", qualifiedByName = "getMainPhone")

    @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
    @Mapping(target = "addresses", source = "addresses", qualifiedByName = "getAddressLines")
    @Mapping(target = "tags", source = "tags", qualifiedByName = "getTagsNames")

    @Mapping(target = "job", source = "job.value")
    @Mapping(target = "officeName", source = "office.officeName")
    @Mapping(target = "employerShortcutName", source = "employerShortcut", qualifiedByName = "getEmployerShortcutName")
    @Mapping(target = "contactOwnerShortcutName", source = "contactOwnerShortcut", qualifiedByName = "getContactOwnerShortcutNames")
    public abstract ContactModelDTO contactToContactModelDTO(Contact contact);

    @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmail")
    @Mapping(target = "phone", source = "contact", qualifiedByName = "getMainPhone")
    @Mapping(target = "job", source = "job.value")
    @Mapping(target = "officeName", source = "office.officeName")
    @Mapping(target = "employerShortcutName", source = "employerShortcut", qualifiedByName = "getEmployerShortcutName")
    public abstract ContactMiniModelDTO contactToContactMiniModelDTO(Contact contact);

    public abstract ContactNameModelDTO contactToContactNameModelDTO(Contact contact);

    public abstract KycContactModelDTO kycContactToKycContactModelDTO(KycContact kycContact);

  @Named("toStringTimestamp")
  public String toStringTimestamp(Long value) {
    if (value == null) return null;
    return Instant.ofEpochSecond(value)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  @Named("dateToString")
  protected String dateToString(Date value) {
    if (value == null) return null;
    return new java.sql.Timestamp(value.getTime())
            .toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }
  @Named("getIntroducersNames")
  public Set<String> getIntroducersNames(List<AfricinvestEntity> introducersNames) {
    if (introducersNames == null) return Collections.emptySet();
    return introducersNames.stream()
            .map(entity -> entity.getSummary().getName())
            .collect(Collectors.toSet());
  }


  @Mapping(target = "email", source = "contact", qualifiedByName = "getMainEmail")
  @Mapping(target = "phone", source = "contact", qualifiedByName = "getMainPhone")

  @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
  @Mapping(target = "addresses", source = "addresses", qualifiedByName = "getAddressLines")
  @Mapping(target = "tags", source = "tags", qualifiedByName = "getTagsNames")

  @Mapping(target = "job", source = "job.value")
  @Mapping(target = "officeName", source = "office.officeName")
  @Mapping(target = "employerShortcutName", source = "employerShortcut", qualifiedByName = "getEmployerShortcutName")
  @Mapping(target = "contactOwnerShortcutName", source = "contactOwnerShortcut", qualifiedByName = "getContactOwnerShortcutNames")

  @Mapping(target = "categories", ignore = true)
  @Mapping(target = "introducers", source = "introducers", qualifiedByName = "getIntroducersNames")

  @Mapping(target = "introducedDate", source = "introducedDate")
  @Mapping(target = "creationDate", source = "creationDate")

  @Mapping(target = "activities",source = "activities")

  public abstract ContactDetailsModelDTO contactToContactDetailModelDTO(Contact contact);

}
