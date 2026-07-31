package com.africinvest.erp.converters.mappers.mailing;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.mailing.MailJob;
import com.africinvest.erp.dto.mailing.MailJobDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class})
public interface MailJobMapper {

  @Mapping(target = "creationDate", source = "creationDate", qualifiedByName = "convertDateToTimestamp")
  MailJobDto mailJobToMailJobDto(MailJob mailJob);

  @Mapping(target = "creationDate", source = "creationDate", qualifiedByName = "convertTimestampToDate")
  MailJob mailJobDtoToMailJob(MailJobDto mailJobDto);
}
