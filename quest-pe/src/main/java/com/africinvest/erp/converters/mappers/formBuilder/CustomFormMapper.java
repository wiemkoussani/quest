package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.dto.formBuilder.CustomFormDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomFieldSetMapper.class,})
public interface CustomFormMapper {

  CustomFormDto customFormToCustomFormDto(CustomForm customForm);

  @Mapping(target = "fieldSets", ignore = true)
  CustomForm customFormDtoToCustomForm(CustomFormDto customFormDto);
}
