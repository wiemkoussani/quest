package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.RealTransportReservation;
import com.africinvest.erp.dto.mission.RealTransportReservationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class})
public interface RealTransportReservationMapper {
  RealTransportReservationDto realTransportReservationToRealTransportReservationDto(RealTransportReservation realTransportReservation);

  RealTransportReservation realTransportReservationDtoToRealTransportReservation(RealTransportReservationDto realTransportReservationDto);
}
