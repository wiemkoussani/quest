package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.mobile.dto.crm.ContactGridMobileDto;
import com.africinvest.mobile.dto.crm.ContactMobileDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {ActivityMapper.class, ContactRelationMapper.class,
    ContactMapper.class, AfricinvestEntityMapper.class,
    DocumentMapper.class, ParameterMapper.class})

public interface ContactMobileMapper {


  @Mapping(target = "employerFullName", source = "employee", qualifiedByName = "getNameFromAfricinvestEntity")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "mainPhoneNumber", source = "mainPhone")
  @Mapping(target = "mainEmail", source = "mainMail")
  ContactMobileDto contactToContactMobileDto(Contact contact);


  @Mapping(target = "company", source = "employerShortcut.name")
  @Mapping(target = "type", source = "employerShortcut.subType", qualifiedByName = "toReadableEntitySubtypeString")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "contactOwnerShortcut", source = "contact", qualifiedByName = "getContactOwnerShortcutNames")
  ContactGridMobileDto contactToContactGridMobileDto(Contact contact);


}
