package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import com.africinvest.erp.dto.formBuilder.CustomFieldSetDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomFieldMapper.class, CustomFormMapper.class, VisibilityConfigurationMapper.class})
public interface CustomFieldSetMapper {

  @Mapping(target = "order", source = "fieldsetOrder")
  @Mapping(target = "customForm", ignore = true)
  CustomFieldSetDto customFieldsetToCustomFieldSetDto(CustomFieldset customFieldset);

  @Mapping(target = "fieldsetOrder", source = "order")
  @Mapping(target = "customForm", ignore = true)
  @Mapping(target = "fields", ignore = true)
  CustomFieldset customFieldSetDtoToCustomFieldSet(CustomFieldSetDto customFieldSetDto);
}
