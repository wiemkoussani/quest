package com.africinvest.erp.converters.mappers.position;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.position.PositionFieldValues;
import com.africinvest.erp.dto.position.PositionFieldValueModelDTO;
import com.africinvest.erp.dto.position.PositionFieldValuesDto;
import org.mapstruct.Mapper;


@Mapper(config = GlobalMapperConfig.class, uses = {PositionFieldsMapper.class})
public interface PositionFieldValuesMapper {

    PositionFieldValuesDto  positionFieldValuesToPositionFieldValuesDto(PositionFieldValues  positionFieldValues);
    PositionFieldValues  positionFieldValuesDtoToPositionFieldValues(PositionFieldValuesDto  positionFieldValuesDto);
    // New method for ModelDTO
    PositionFieldValueModelDTO positionFieldValuesToPositionFieldValueModelDTO(PositionFieldValues positionFieldValues);
    PositionFieldValues positionFieldValueModelDTOToPositionFieldValues(PositionFieldValueModelDTO modelDTO);
}
