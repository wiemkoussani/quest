package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.OutlookContactDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;

import java.util.ArrayList;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class,
    ParameterMapper.class})

public abstract class ConflictedOutlookContactMapper {

  @Autowired
  AfricinvestEntityMapper africinvestEntityMapper;


  @Mapping(target = "job", source = "jobTitle")
  @Mapping(target = "jobTitle", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "employee", source = "employedBy")
  public abstract ConflictedOutlookContact outlookContactDtoToConflictedOutlookContact(
      OutlookContactDto contact);


  @Mapping(target = "employee", source = "employee", qualifiedByName = "getEmployee")
  @Mapping(target = "employerShortcut", source = "employee.summary")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "info", source = "conflictedOutlookContact", qualifiedByName = "getInfo")
  public abstract Contact conflictedOutlookContactToContact(
      ConflictedOutlookContact conflictedOutlookContact);


  @Mapping(target = "employedBy", source = "employee")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "id", ignore = true)
  public abstract ContactDto conflictedOutlookContactToContactDto(
      ConflictedOutlookContact conflictedOutlookContact);


  @Mapping(target = "type", source = "employee.entitySubType")
  @Mapping(target = "identicalContactId", source = "identicalContact.id")
  @Mapping(target = "email", source = "mainMail")
  @Mapping(target = "phone", source = "mainPhone")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "sameMailTest", source = "contact", qualifiedByName = "getSameMailTest")
  public abstract ContactGridDto conflictedOutlookContactToContactGridDto(
      ConflictedOutlookContact contact);

  @Named("getSameMailTest")
  protected boolean getSameMailTest(ConflictedOutlookContact conflictedOutlookContact) {
    if (conflictedOutlookContact.getIdenticalContact() == null) {
      return false;
    }
    for (ContactInfo contactInfo : conflictedOutlookContact.getIdenticalContact().getInfo()) {
      if (contactInfo.isMain() && contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL)
          && contactInfo.getValue().equals(conflictedOutlookContact.getMainMail())) {
        return true;
      }
    }
    return false;
  }

  @Named("getEmployee")
  protected AfricinvestEntity getEmployee(AfricinvestEntity africinvestEntity) {
    return africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(
        africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(africinvestEntity));
  }

  @Named("getInfo")
  protected List<ContactInfo> getInfo(ConflictedOutlookContact conflictedOutlookContact) {
    List<ContactInfo> contactInfos = new ArrayList<>();
    if (conflictedOutlookContact.getMainMail() != null) {
      ContactInfo contactInfo = new ContactInfo();
      contactInfo.setExclusive(true);
      contactInfo.setMain(true);
      contactInfo.setInfoType(ContactInfoEnum.EMAIL);
      contactInfo.setValue(conflictedOutlookContact.getMainMail());
      contactInfos.add(contactInfo);
    }
    if (conflictedOutlookContact.getMainPhone() != null) {
      ContactInfo contactInfo = new ContactInfo();
      contactInfo.setExclusive(true);
      contactInfo.setMain(true);
      contactInfo.setInfoType(ContactInfoEnum.PHONE);
      contactInfo.setValue(conflictedOutlookContact.getMainPhone());
      contactInfos.add(contactInfo);
    }
    return contactInfos;
  }

}
