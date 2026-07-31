package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.ComplianceRuleMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.VisibilityConfiguration;
import com.africinvest.erp.dto.formBuilder.VisibilityConfigurationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ComplianceRuleMapper.class})
public interface VisibilityConfigurationMapper {

  VisibilityConfiguration visibilityConfigurationDtoToVisibilityConfiguration(
      VisibilityConfigurationDto visibilityConfigurationDto);

  VisibilityConfigurationDto visibilityConfigurationToVisibilityConfigurationDto(
      VisibilityConfiguration visibilityConfiguration);
}
