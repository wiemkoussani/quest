package com.africinvest.erp.service.Mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.OtherReservationDto;
import com.africinvest.erp.dto.mission.OtherReservationFilterDto;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface IOtherReservationService {

  List<OtherReservationDto> getOtherReservations(Long id);

  void saveOtherReservation(OtherReservationDto otherReservationDto, Long missionRequestId);

  void deleteOtherReservation(Long id);

  ResultListWrapper<OtherReservationDto> getOtherReservationPage(OtherReservationFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig);
}
