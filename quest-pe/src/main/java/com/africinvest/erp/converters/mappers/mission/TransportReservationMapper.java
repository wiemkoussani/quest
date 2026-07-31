package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.TransportReservation;
import com.africinvest.erp.dto.mission.TransportReservationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {BudgetMapper.class})
public interface TransportReservationMapper {

  TransportReservationDto transportReservationToTransportReservationDto(TransportReservation transportReservation);

  TransportReservation transportReservationDtoToTransportReservation(TransportReservationDto transportReservationDto);
}
