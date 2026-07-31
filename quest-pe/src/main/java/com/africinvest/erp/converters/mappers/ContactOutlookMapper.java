package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.dto.crm.KycContactDto;
import com.africinvest.erp.dto.crm.OutlookContactDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, ActivityMapper.class,
    ParameterMapper.class,
    ContactRelationMapper.class, AfricinvestEntityMapper.class, LocationMapper.class,
    ContactMapper.class, AddressMapper.class})

public abstract class ContactOutlookMapper {


  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "type", source = "employee.entitySubType")
  @Mapping(target = "employedBy", source = "employee")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "profilePicture", ignore = true)
  @Mapping(target = "businessCard", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "tags", ignore = true)
  @Mapping(target = "addresses", ignore = true)
  @Mapping(target = "linkedTo", ignore = true)
  @Mapping(target = "linkedToParameters", ignore = true)
  @Mapping(target = "categories", ignore = true)
  @Mapping(target = "office", ignore = true)
  public abstract OutlookContactDto contactToOutlookContactDto(Contact contact);


  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "employedBy", source = "employee")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "profilePicture", ignore = true)
  @Mapping(target = "businessCard", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "tags", ignore = true)
  @Mapping(target = "addresses", ignore = true)
  @Mapping(target = "linkedTo", ignore = true)
  @Mapping(target = "linkedToParameters", ignore = true)
  @Mapping(target = "jobTitle", ignore = true)
  @Mapping(target = "categories", ignore = true)
  @Mapping(target = "office", ignore = true)
  protected abstract OutlookContactDto contactToOutlookContactDto(Contact contact,
      @MappingTarget OutlookContactDto outlookContactDto);


  @Mapping(target = "jobTitle", source = "job")
  @Mapping(target = "type", source = "employee.entitySubType")
  @Mapping(target = "conflicted", constant = "true")
  @Mapping(target = "kyc", ignore = true)
  protected abstract OutlookContactDto conflictedOutlookContactToOutlookContactDto(
      ConflictedOutlookContact contact, @MappingTarget OutlookContactDto outlookContactDto);


  public OutlookContactDto conflictedOutlookContactToOutlookContactDto(
      ConflictedOutlookContact contact) {
    OutlookContactDto outlookContactDto = new OutlookContactDto();
    outlookContactDto = contactToOutlookContactDto(contact.getIdenticalContact(),
        outlookContactDto);
    outlookContactDto = conflictedOutlookContactToOutlookContactDto(contact, outlookContactDto);
    return outlookContactDto;
  }

  @Named("getKycContactDto")
  protected KycContactDto getKycContactDto(Contact contact) {
    KycContactDto contactDto = new KycContactDto();
    contactDto.setPep(contact.getIsPep());
    return contactDto;
  }
}

