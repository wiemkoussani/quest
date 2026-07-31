package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.dto.crm.MailConfigurationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface MailConfigurationMapper {


  MailConfiguration mailConfigurationDtoToMailConfiguration(
      MailConfigurationDto mailConfigurationDto);


  MailConfigurationDto mailConfigurationToMailConfigurationDto(MailConfiguration mailConfiguration);
}
