package com.africinvest.erp.service.impl.Mission;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.mission.BudgetMapper;
import com.africinvest.erp.converters.mappers.mission.MissionRequestMapper;
import com.africinvest.erp.converters.mappers.mission.OtherReservationMapper;
import com.africinvest.erp.converters.mappers.mission.TransportReservationMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.repository.mission.BudgetRepository;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.mission.OtherReservationRepository;
import com.africinvest.erp.repository.mission.TransportReservationRepository;
import com.africinvest.erp.service.Mission.IMissionRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MissionRequestServiceImpl implements IMissionRequestService {

  private final MissionRequestRepository missionRequestRepository;
  private final TransportReservationMapper transportReservationMapper;
  private final OtherReservationMapper otherReservationMapper;
  private final TransportReservationRepository transportReservationRepository;
  private final OtherReservationRepository otherReservationRepository;
  private final BudgetRepository budgetRepository;
  private final BudgetMapper budgetMapper;
  private final MissionRequestMapper missionRequestMapper;
  private final DocumentMapper documentMapper;
  @PersistenceContext
  private EntityManager entityManager;

  @Override
  @Transactional
  public MissionRequestDto saveMissionRequest(MissionRequestDto missionRequestDto) {

    MissionRequest missionRequest = missionRequestMapper.missionRequestDtoToMissionRequest(missionRequestDto);
    MissionRequest savedRequest = missionRequestRepository.save(missionRequest);
    return missionRequestMapper.missionRequestToMissionRequestDto(savedRequest);
  }


  @Override
  @Transactional
  public ResultListWrapper<MissionRequestDto> getAllMissionRequests(Integer pageNo,
      Integer pageSize, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("label", "startDate", "endDate", "departure.name", "destination.name",
            "placesToVisit.name", "description", "objective", "missionRequestStatus"));
    Pageable paging = PageRequest.of(pageNo - 1, pageSize);
    Specification<MissionRequest> specification = Specification.where(
        new EntitySpecification<MissionRequest>(specificationConfig));
    List<MissionRequest> requests = missionRequestRepository.findAll(specification, paging)
        .getContent();
    List<MissionRequestDto> result = new ArrayList<>();
    for (MissionRequest request : requests) {
      request = setUniquePlacesToVisit(request);
      result.add(missionRequestMapper.missionRequestToMissionRequestDto(request));
    }
    long count = missionRequestRepository.count(specification);
    return new ResultListWrapper<>(count, result);
  }

  @Override
  public void deleteMissionRequest(Long id) {

    missionRequestRepository.deleteById(id);
  }

  @Override
  @Transactional
  public MissionRequestDto getRequest(Long id) {
    MissionRequest missionRequest = missionRequestRepository.findById(id).get();
    missionRequest = setUniquePlacesToVisit(missionRequest);
    if (missionRequest != null) {
      return missionRequestMapper.missionRequestToMissionRequestDto(
          missionRequest);
    } else {
      return missionRequestMapper.missionRequestToMissionRequestDto(
          new MissionRequest());
    }
  }


  public MissionRequest setUniquePlacesToVisit(MissionRequest missionRequest) {
    List<Location> placesToVisit = missionRequest.getPlacesToVisit();

    // Create a Set to store unique locations
    Set<Location> uniqueLocations = new HashSet<>(placesToVisit);

    // Clear the existing list and add the unique locations back
    placesToVisit.clear();
    placesToVisit.addAll(uniqueLocations);
    missionRequest.setPlacesToVisit(new ArrayList<>());
    missionRequest.setPlacesToVisit(placesToVisit);
    return missionRequest;
  }


}
