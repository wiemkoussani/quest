package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.EnvironmentOverviewFieldsMapper;
import com.africinvest.erp.converters.mappers.OverviewConfigurationMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.FieldOption;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldShortcutDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {FieldOptionMapper.class,
    OverviewConfigurationMapper.class,
    VisibilityConfigurationMapper.class,
    EnvironmentOverviewFieldsMapper.class})
public interface CustomFieldMapper {

  @Mapping(target = "parentFieldSet", ignore = true)
  @Mapping(target = "customFieldValues", ignore = true)
  @Mapping(target = "order", source = "fieldOrder")
  CustomFieldDto customFieldToCustomFieldDto(CustomField customField);

  @Named("customFieldToCustomFieldShortcutDto")
  CustomFieldShortcutDto customFieldToCustomFieldShortcutDto(CustomField customField);

  @Mapping(target = "parentFieldSet", ignore = true)
  @Mapping(target = "customFieldValues", ignore = true)
  @Mapping(target = "fieldOrder", source = "order")
  CustomField customFieldDtoToCustomField(CustomFieldDto customFieldDto);

  List<CustomFieldDto> customFieldsToCustomFieldDtos(List<CustomField> customFields);

  List<CustomField> customFieldDtosToCustomFields(List<CustomFieldDto> customFieldDto);

  @AfterMapping
  default void setFieldOptionsParent(@MappingTarget CustomField customField) {
    if (customField.getOptions() != null) {
      for (FieldOption option : customField.getOptions()) {
        option.setParentField(customField);
      }
    }
  }
}
