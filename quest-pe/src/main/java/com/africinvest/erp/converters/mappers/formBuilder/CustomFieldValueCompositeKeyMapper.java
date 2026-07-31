package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomFieldValueCompositeKey;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueCompositeKeyDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface CustomFieldValueCompositeKeyMapper {

  CustomFieldValueCompositeKeyDto customFieldValueCompositeKeyToCustomFieldValueCompositeKeyDto(
      CustomFieldValueCompositeKey customFieldValueCompositeKey);

  CustomFieldValueCompositeKey customFieldValueCompositeKeyDtoToCustomFieldValueCompositeKey(
      CustomFieldValueCompositeKeyDto customFieldValueCompositeKeyDto);
}
