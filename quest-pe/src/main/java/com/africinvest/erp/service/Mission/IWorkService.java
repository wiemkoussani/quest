package com.africinvest.erp.service.Mission;

import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.mission.WorkDto;
import java.util.Date;
import java.util.List;

public interface IWorkService {

  List<EventCalendarDto> getWorkEventsBetweenDatesByMission(Date startDate, Date endDate,
      Long missionId);

  List<WorkDto> getWorksBetweenDatesByMission(Date startDate, Date endDate, Long missionId);

  WorkDto saveWork(Long id, WorkDto workDto);

  void deleteWork(Long id);
}
