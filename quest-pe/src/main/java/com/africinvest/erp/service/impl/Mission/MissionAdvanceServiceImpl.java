package com.africinvest.erp.service.impl.Mission;

import com.africinvest.erp.converters.mappers.mission.MissionAdvanceMapper;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionAdvance;
import com.africinvest.erp.dto.mission.MissionAdvanceDto;
import com.africinvest.erp.enumerations.MissionAdvanceStatusEnum;
import com.africinvest.erp.repository.mission.MissionAdvanceRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.service.Mission.IMissionAdvanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionAdvanceServiceImpl implements IMissionAdvanceService {

  private final MissionRepository missionRepository;
  private final MissionAdvanceRepository missionAdvanceRepository;
  private final MissionAdvanceMapper missionAdvanceMapper;

  @Override
  public MissionAdvanceDto saveMissionAdvance(MissionAdvanceDto missionAdvanceDto, Long missionId,
      boolean send) {
    Mission mission = missionRepository.findById(missionId).get();
    if (missionAdvanceDto.getId() != null) {
      mission.getMissionAdvances()
          .remove(missionAdvanceRepository.getReferenceById(missionAdvanceDto.getId()));
    }
    missionAdvanceDto.setStatus(
        send ? MissionAdvanceStatusEnum.SENT : MissionAdvanceStatusEnum.DRAFT);
    MissionAdvance missionAdvanceSaved = missionAdvanceRepository.save(
        missionAdvanceMapper.missionAdvanceDtoToMissionAdvance(missionAdvanceDto));
    mission.getMissionAdvances().add(missionAdvanceSaved);
    missionRepository.save(mission);
    return (missionAdvanceMapper.missionAdvanceToMissionAdvanceDto(missionAdvanceSaved));
  }

  @Override
  public List<MissionAdvanceDto> getMissionAdvancesByMissionId(Long missionId) {
    Mission mission = missionRepository.findById(missionId).get();
    List<MissionAdvanceDto> missionAdvancesDto = new ArrayList<>();
    for (MissionAdvance missionAdvance : mission.getMissionAdvances()) {
      missionAdvancesDto.add(
          missionAdvanceMapper.missionAdvanceToMissionAdvanceDto(missionAdvance));
    }
    return missionAdvancesDto;
  }

  @Override
  public void deleteMissionAdvance(Long missionAdvanceId) {
    missionAdvanceRepository.deleteById(missionAdvanceId);
  }

  @Transactional
  @Override
  public List<MissionAdvanceDto> approveOrRejectAdvances(List<Long> ids, boolean approve) {
    List<MissionAdvanceDto> advances = new ArrayList<>();
    for (int i = 0; i < ids.size(); i++) {
      MissionAdvance advance = missionAdvanceRepository.findById(ids.get(i)).get();
      if (approve) {
        advance.setStatus(MissionAdvanceStatusEnum.APPROVED);
      } else {
        advance.setStatus(MissionAdvanceStatusEnum.REJECTED);
      }
      advances.add(
          missionAdvanceMapper.missionAdvanceToMissionAdvanceDto(
              missionAdvanceRepository.save(advance)));
    }
    return advances;
  }

  @Transactional
  @Override
  public void deleteAdvances(List<Long> ids) {
    for (int i = 0; i < ids.size(); i++) {
      missionAdvanceRepository.deleteById(ids.get(i));
    }

  }
}
