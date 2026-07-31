package com.africinvest.erp.converters.mappers.mailing;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.mailing.MailingMergeTagsDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface MailingMergeTagsMapper {

  MailingMergeTagsDto mailingMergeTagsToMailingMergeTagsDto(MailingMergeTags mailingMergeTags);

  MailingMergeTags mailingMergeTagsDtoToMailingMergeTags(MailingMergeTagsDto mailingMergeTagsDto);
}
