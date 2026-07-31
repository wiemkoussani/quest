package com.africinvest.erp.service.impl.Mission;

import com.africinvest.erp.converters.mappers.mission.WorkMapper;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.Work;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.mission.WorkDto;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.mission.WorkRepository;
import com.africinvest.erp.service.Mission.IWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkServiceImpl implements IWorkService {

  private final WorkRepository workRepository;
  private final MissionRepository missionRepository;

  private final WorkMapper workMapper;

  @Override
  public List<EventCalendarDto> getWorkEventsBetweenDatesByMission(Date startDate, Date endDate,
                                                                   Long missionId) {

    List<EventCalendarDto> eventsDto = new ArrayList<>();
    List<Work> workList = workRepository.findBetweenDatesByMission(startDate, endDate, missionId);
    for (Work work : workList) {
      eventsDto.add(workMapper.workToEventCalendarDto(work));
    }
    return eventsDto;
  }

  @Override
  public List<WorkDto> getWorksBetweenDatesByMission(Date startDate, Date endDate, Long missionId) {
    List<WorkDto> worksDto = new ArrayList<>();
    List<Work> workList = workRepository.findBetweenDatesByMission(startDate, endDate, missionId);
    for (Work work : workList) {
      worksDto.add(workMapper.workToWorkDto(work));
    }
    return worksDto;
  }

  @Override
  public WorkDto saveWork(Long id, WorkDto workDto) {
    Mission mission = missionRepository.getReferenceById(id);
    Work workToSaved = workRepository.save(workMapper.workDtoToWork(workDto));
    workToSaved.setMission(mission);

    Work workSaved = workRepository.save(workToSaved);
    return workMapper.workToWorkDto(workSaved);
  }

  @Override
  public void deleteWork(Long id) {
    workRepository.deleteById(id);
  }
}
