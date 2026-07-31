package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.parameter.Unit;
import com.africinvest.erp.dto.parameter.UnitDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface UnitMapper {

  @Mapping(target = "value", source = "name")
  UnitDto unitToUnitDto(Unit unit);

}
