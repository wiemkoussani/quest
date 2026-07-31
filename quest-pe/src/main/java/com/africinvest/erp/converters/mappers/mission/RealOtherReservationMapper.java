package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.RealOtherReservation;
import com.africinvest.erp.dto.mission.RealOtherReservationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class})
public interface RealOtherReservationMapper {

  RealOtherReservationDto realOtherReservationToRealOtherReservationDto(RealOtherReservation realOtherReservation);

  RealOtherReservation realOtherReservationDtoToRealOtherReservation(RealOtherReservationDto realOtherReservationDto);
}
