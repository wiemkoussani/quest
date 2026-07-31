package com.africinvest.erp.service.impl.Mission;

import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.converters.mappers.mission.RealOtherReservationMapper;
import com.africinvest.erp.converters.mappers.mission.RealTransportReservationMapper;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.RealOtherReservation;
import com.africinvest.erp.domain.mission.RealTransportReservation;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.RealOtherReservationDto;
import com.africinvest.erp.dto.mission.RealTransportReservationDto;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.mission.RealOtherReservationRepository;
import com.africinvest.erp.repository.mission.RealTransportReservationRepository;
import com.africinvest.erp.service.Mission.IRealReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RealReservationServiceImpl implements IRealReservationService {

  private final MissionRepository missionRepository;
  private final RealTransportReservationRepository realTransportReservationRepository;
  private final RealOtherReservationRepository realOtherReservationRepository;
  private final RealOtherReservationMapper realOtherReservationMapper;
  private final RealTransportReservationMapper realTransportReservationMapper;
  private final MissionMapper missionMapper;

  @Override
  @Transactional
  public MissionDto saveTransportReservation(
      List<RealTransportReservationDto> realTransportReservationsDto, Long id) {
    Mission mission = missionRepository.findById(id).get();
    List<RealTransportReservation> realTransportReservations = new ArrayList<>();
    for (RealTransportReservationDto realTransportReservationDto : realTransportReservationsDto) {
      RealTransportReservation realTransportReservation = realTransportReservationMapper.realTransportReservationDtoToRealTransportReservation(realTransportReservationDto);
      realTransportReservations.add(realTransportReservation);
    }
    realTransportReservationRepository.saveAll(realTransportReservations);
    mission.setRealTransportReservation(realTransportReservations);
    Mission missionSaved = missionRepository.save(mission);
    return (missionMapper.missionToMissionDto(missionSaved));
  }

  @Override
  @Transactional
  public void deleteTransportReservation(List<Long> ids) {
    realTransportReservationRepository.deleteByIds(ids);
  }

  @Override
  @Transactional
  public MissionDto saveOtherReservation(List<RealOtherReservationDto> realOtherReservationsDto,
                                         Long id) {
    Mission mission = missionRepository.findById(id).get();
    List<RealOtherReservation> realOtherReservations = new ArrayList<>();
    for (RealOtherReservationDto realOtherReservationDto : realOtherReservationsDto) {
      RealOtherReservation realOtherReservation = realOtherReservationMapper.realOtherReservationDtoToRealOtherReservation(realOtherReservationDto);
      realOtherReservations.add(realOtherReservation);
    }
    realOtherReservationRepository.saveAll(realOtherReservations);
    mission.setRealOtherReservation(realOtherReservations);
    Mission missionSaved = missionRepository.save(mission);
    return (missionMapper.missionToMissionDto(missionSaved));
  }

  @Override
  @Transactional
  public void deleteOtherReservation(List<Long> ids) {
    realOtherReservationRepository.deleteByIds(ids);
  }
}
