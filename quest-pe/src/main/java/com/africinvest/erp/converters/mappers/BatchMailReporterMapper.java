package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.dto.quartzMail.BatchMailReporterDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface BatchMailReporterMapper {

  MailReporter batchMailReporterDtoToMailReporter(BatchMailReporterDto batchMailReporterDto);

  BatchMailReporterDto mailReporterToBatchMailReporterDto(MailReporter mailReporter);
}
