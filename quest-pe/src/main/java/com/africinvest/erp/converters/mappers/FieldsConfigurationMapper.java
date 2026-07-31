package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.FieldsConfiguration;
import com.africinvest.erp.dto.configuration.FieldsConfigurationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface FieldsConfigurationMapper {

  @Mapping(target = "key", source = "fieldKey")
  FieldsConfigurationDto fieldsConfigurationToFieldsConfigurationDto(
      FieldsConfiguration fieldsConfiguration);

  @Mapping(target = "fieldKey", source = "key")
  FieldsConfiguration fieldsConfigurationDtoToFieldsConfiguration(
      FieldsConfigurationDto fieldsConfigurationDto);


}
