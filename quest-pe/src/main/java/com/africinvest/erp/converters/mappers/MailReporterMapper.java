package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.dto.quartzMail.MailReporterDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")

public interface MailReporterMapper {

    public MailReporterDto MailReporterToMailReporterDto(MailReporter mailReporter);

}
