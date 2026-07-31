package com.africinvest.erp.converters.mappers.mission;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.mission.OtherReservation;
import com.africinvest.erp.dto.mission.OtherReservationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {BudgetMapper.class})
public interface OtherReservationMapper {

  OtherReservationDto otherReservationToOtherReservationDto(OtherReservation otherReservation);

  OtherReservation otherReservationDtoToOtherReservation(OtherReservationDto otherReservationDto);
}
