package com.africinvest.erp.converters.mappers.position;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.position.PositionModelDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class,PositionFieldValuesMapper.class})
public interface PositionMapper {

  @Mapping(target = "lastModification", source = "lastModification", qualifiedByName = "convertDateToTimestamp")
  PositionDto positionToPositionDTO(Position position);

  @Mapping(target = "lastModification", source = "lastModification", qualifiedByName = "convertTimestampToDate")
  Position positionDtoToPosition(PositionDto positionDto);

  PositionModelDTO positionToDynamicPositionDTO(Position position);
}
