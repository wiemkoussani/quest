package com.africinvest.erp.service.Mission;

import com.africinvest.erp.dto.mission.MissionAdvanceDto;
import java.util.List;

public interface IMissionAdvanceService {

  MissionAdvanceDto saveMissionAdvance(MissionAdvanceDto missionAdvanceDto, Long missionId,
      boolean send);

  List<MissionAdvanceDto> getMissionAdvancesByMissionId(Long missionId);

  void deleteMissionAdvance(Long missionAdvanceId);

  List<MissionAdvanceDto> approveOrRejectAdvances(List<Long> ids, boolean approve);

  void deleteAdvances(List<Long> ids);
}
