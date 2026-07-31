package com.africinvest.erp.converters.mappers.position;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.dto.position.PositionFieldModelDTO;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import java.util.List;

import com.africinvest.erp.dto.position.PositionFieldsLiteDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class,
        CashflowPositionFieldsLinkMapper.class,CashflowPositionFieldsLinkMapper.class})
public interface PositionFieldsMapper {

  PositionFieldsDto positionFieldsToPositionFieldsDto(PositionFields positionFields);

  List<PositionFieldsDto> positionFieldsListToPositionFieldsDtoList(List<PositionFields> positionFields);

  PositionFields positionFieldsDtoToPositionFields(PositionFieldsDto positionFieldsDto);

  PositionFieldModelDTO positionFieldsToPositionFieldModelDTO(PositionFields positionFields);
  PositionFields positionFieldModelDTOToPositionFields(PositionFieldModelDTO dto);

  PositionFieldsLiteDto positionFieldsToPositionFieldsLiteDto(PositionFields positionFields);
  PositionFields positionFieldLiteDtoToPositionFields(PositionFieldsLiteDto dto);




}
