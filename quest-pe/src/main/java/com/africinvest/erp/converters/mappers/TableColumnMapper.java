package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.dto.shared.dynamicTable.TableColumnDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface TableColumnMapper {
  TableColumnDto tableColumnToTableColumnDto(TableColumn tableColumn);
}
