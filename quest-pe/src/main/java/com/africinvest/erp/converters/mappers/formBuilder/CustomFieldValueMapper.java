package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomFieldValueCompositeKeyMapper.class, CustomFieldMapper.class, SingularValueMapper.class})
public interface CustomFieldValueMapper {

  @Mapping(target = "submittedForm", ignore = true)
  CustomFieldValueDto customFieldValueToCustomFieldValueDto(CustomFieldValue customFieldValue);

  @Mapping(target = "submittedForm", ignore = true)
  CustomFieldValue customFieldValueDtoToCustomFieldValue(CustomFieldValueDto customFieldValueDto);

  List<CustomFieldValue> customFieldValueDtoListToCustomFieldValueList(List<CustomFieldValueDto> customFieldValueDtoList);

  List<CustomFieldValueDto> customFieldValueListToCustomFieldValueDtoList(List<CustomFieldValue> customFieldValueList);

}
