package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsStatusConfigurationDto;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {WorkflowDefinitionMapper.class})
public interface OverviewConfigurationMapper {

  @Mapping(target = "associatedField", ignore = true)
  OverviewFieldsStatusConfigurationDto overviewFieldsStatusConfigurationToOverviewFieldsStatusConfigurationDto(
      OverviewFieldsStatusConfiguration overviewFieldsStatusConfiguration);

  @Mapping(target = "fieldConfigurationByStatus", source = "overviewStatusConfigurations", qualifiedByName = "setOverviewFieldsDtoFieldConfigurationByStatus")
  @Mapping(target = "overviewFieldType", ignore = true)
  @Mapping(target = "labelKey", ignore = true)
  @Mapping(target = "visibilityKey", ignore = true)
  @Mapping(target = "relatedFieldSetEnum", source = "overviewFields", qualifiedByName = "setOverviewFieldsDtoRelatedFieldSetEnum")
  OverviewFieldsDto overviewFieldsToOverviewFieldsDto(OverviewFields overviewFields);

  @Named("overviewFieldsToOverviewFieldsDtoIgnoreFieldConfigurationByStatus")
  @Mapping(target = "fieldConfigurationByStatus", ignore = true)
  @Mapping(target = "overviewFieldType", ignore = true)
  @Mapping(target = "labelKey", ignore = true)
  @Mapping(target = "visibilityKey", ignore = true)
  @Mapping(target = "relatedFieldSetEnum", source = "overviewFields", qualifiedByName = "setOverviewFieldsDtoRelatedFieldSetEnum")
  OverviewFieldsDto overviewFieldsToOverviewFieldsDtoIgnoreFieldConfigurationByStatus(OverviewFields overviewFields);

  @Named("setOverviewFieldsDtoFieldConfigurationByStatus")
  default Map<String, OverviewFieldsStatusConfigurationDto> setOverviewFieldsDtoFieldConfigurationByStatus(
      List<OverviewFieldsStatusConfiguration> overviewStatusConfigurations) {
    Map<String, OverviewFieldsStatusConfigurationDto> fieldConfigurationByStatus = new HashMap<>();
    if (!overviewStatusConfigurations.isEmpty()) {
      for (OverviewFieldsStatusConfiguration overviewStatusConfig : overviewStatusConfigurations) {
        fieldConfigurationByStatus.put(overviewStatusConfig.getStatus().getId().toString(),
            this.overviewFieldsStatusConfigurationToOverviewFieldsStatusConfigurationDto(overviewStatusConfig));
      }
    }
    return fieldConfigurationByStatus;
  }

  @Named("setOverviewFieldsDtoRelatedFieldSetEnum")
  default OverviewFieldRelatedFieldSetEnum setOverviewFieldsDtoRelatedFieldSetEnum(OverviewFields overviewFields) {
    if (overviewFields.getMandatoryFieldsEnum() != null && (overviewFields.getMandatoryFieldsEnum().toString().contains("Custom")
        || overviewFields.getMandatoryFieldsEnum().toString().contains("DYNAMIC"))) {
      return overviewFields.getRelatedFieldSetEnum();
    }
    return null;
  }

  OverviewFields overviewFieldsDtoToOverviewFields(OverviewFieldsDto overviewFieldsDto);

  @Mapping(target = "associatedField", ignore = true)
  OverviewFieldsStatusConfiguration overviewFieldsStatusConfigurationDtoToOverviewFieldsStatusConfiguration(
      OverviewFieldsStatusConfigurationDto overviewFieldsStatusConfigurationDto);

  @Named(value = "overviewFieldsToCustomOverviewFieldsDto")
  OverviewFieldsDto overviewFieldsToCustomOverviewFieldsDto(OverviewFields overviewFields);

  @Named(value = "overviewFieldsDtoToCustomOverviewFields")
  OverviewFields overviewFieldsDtoToCustomOverviewFields(OverviewFieldsDto overviewFieldsDto);

}
