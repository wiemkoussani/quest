package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.dto.shared.dynamicTable.TableVisibilityDetailsDto;
import org.mapstruct.Mapper;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {TableColumnMapper.class})
public interface DynamicTablePropertiesMapper {
  TableVisibilityDetailsDto DynamicTablePropertiesToDynamicTableColumnPropertiesDto(
      DynamicTableDetails dynamicTableColumnProperties);

  DynamicTableDetails DynamicTableColumnPropertiesDtoToDynamicTableDetails(
      TableVisibilityDetailsDto dynamicTablePropertiesDto);
}
