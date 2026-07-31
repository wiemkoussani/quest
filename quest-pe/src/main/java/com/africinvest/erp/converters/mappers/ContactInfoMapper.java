package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactEmail;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.Email;
import com.africinvest.erp.dto.crm.ContactEmailDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.EmailDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, ContactMapper.class,
    DocumentMapper.class, ParameterMapper.class})

public abstract class ContactInfoMapper {


  @Autowired
  protected AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  protected ContactMapper contactMapper;


  public abstract Email emailDtoToEmail(EmailDto dto);

  @Mapping(target = "owner", source = "mailOwner", qualifiedByName = "getContactName")
  public abstract EmailDto emailToEmailDto(Email email);


  @Mapping(target = "attachment", ignore = true)
  public abstract ContactEmail contactEmailDtoToContactEmail(ContactEmailDto dto);


  public abstract ContactEmailDto contactEmailToContactEmailDto(ContactEmail contactEmail);


  public abstract ContactInfoDto contactInfoToContactInfoDto(ContactInfo contactInfo);


  public abstract List<ContactInfoDto> contactInfoListToContactInfoDtoList(
      List<ContactInfo> contactInfos);
  public abstract List<ContactInfo> contactInfoDtoListToContactInfoList(
          List<ContactInfoDto> contactInfos);

  public abstract ContactInfo ContactInfoDtoToContactInfo(ContactInfoDto contactInfoDto);

  @Named("getContactName")
  protected String getContactName(Contact contact) {
    return africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(contact).getName();
  }

  public void test() {
    contactMapper.getContactOwnerShortcutNames(null);
  }

}
