package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.dto.quartzMail.MailHistoryDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class,uses = {MailReporterMapper.class,MailObjectMapper.class})
public interface MailTaskMapper {
    public MailHistoryDto MailTaskToMailTaskDto(MailTask mailTask);

}
