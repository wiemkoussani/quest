package com.africinvest.erp.converters.mappers.mailing;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.dto.mailing.MailTemplateDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, MailingMergeTagsMapper.class})
public interface MailTemplateMapper {

  @Mapping(target = "creationDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  MailTemplateDto mailTemplateToMailTemplateDto(MailTemplate mailTemplate);

  @Mapping(target = "creationDate", source = "creationDate", qualifiedByName = "convertTimestampToDate")
  MailTemplate mailTemplateDtoToMailTemplate(MailTemplateDto mailTemplateDto);

  @Mapping(target = "creationDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  List<MailTemplateDto> mailTemplateListToMailTemplateDtoList(List<MailTemplate> mailTemplateList);
}
