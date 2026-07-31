package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.FieldOption;
import com.africinvest.erp.dto.formBuilder.FieldOptionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomFieldMapper.class})
public interface FieldOptionMapper {

  @Mapping(target = "order", source = "optionOrder")
  @Mapping(target = "parentField", ignore = true)
  FieldOptionDto fieldOptionToFieldOptionDto(FieldOption fieldOption);

  @Mapping(target = "optionOrder", source = "order")
  @Mapping(target = "parentField", ignore = true)
  FieldOption fieldOptionDtoToFieldOption(FieldOptionDto fieldOptionDto);

}
