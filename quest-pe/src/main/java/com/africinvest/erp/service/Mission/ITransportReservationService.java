package com.africinvest.erp.service.Mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.dto.mission.TransportReservationDto;
import com.africinvest.erp.dto.mission.TransportReservationFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface ITransportReservationService {

  List<TransportReservationDto> getTransportReservations(MissionRequestDto missionRequest);

  void deleteTransportReservation(Long id);

  void saveTransportReservation(TransportReservationDto transportReservationsDto, Long missionRequestId);

  ResultListWrapper<TransportReservationDto> getTransportReservationPage(TransportReservationFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig);
}
