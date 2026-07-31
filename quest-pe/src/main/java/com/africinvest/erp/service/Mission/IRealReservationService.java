package com.africinvest.erp.service.Mission;

import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.RealOtherReservationDto;
import com.africinvest.erp.dto.mission.RealTransportReservationDto;
import java.util.List;

public interface IRealReservationService {

  MissionDto saveTransportReservation(
      List<RealTransportReservationDto> realTransportReservationsDto, Long id);

  void deleteTransportReservation(List<Long> ids);

  MissionDto saveOtherReservation(List<RealOtherReservationDto> realOtherReservationsDto, Long id);

  void deleteOtherReservation(List<Long> ids);
}
