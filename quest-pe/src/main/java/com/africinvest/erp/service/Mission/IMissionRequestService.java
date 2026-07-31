package com.africinvest.erp.service.Mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;

public interface IMissionRequestService {

  MissionRequestDto saveMissionRequest(MissionRequestDto missionRequestDto);


  ResultListWrapper<MissionRequestDto> getAllMissionRequests(Integer pageNo, Integer pageSize,
      SpecificationConfig specificationConfig);

  void deleteMissionRequest(Long id);

  MissionRequestDto getRequest(Long id);


}
