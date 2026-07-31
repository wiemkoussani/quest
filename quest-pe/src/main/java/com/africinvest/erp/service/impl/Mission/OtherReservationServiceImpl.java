package com.africinvest.erp.service.impl.Mission;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.mission.OtherReservationMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.mission.OtherReservation;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.OtherReservationDto;
import com.africinvest.erp.dto.mission.OtherReservationFilterDto;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.mission.OtherReservationRepository;
import com.africinvest.erp.repository.specification.OtherReservationSpecification;
import com.africinvest.erp.service.Mission.IOtherReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtherReservationServiceImpl implements IOtherReservationService {

  private final MissionRequestRepository missionRequestRepository;
  private final OtherReservationMapper otherReservationMapper;
  private final OtherReservationRepository otherReservationRepository;

  @Override
  public List<OtherReservationDto> getOtherReservations(Long id) {
    List<OtherReservation> otherReservations = missionRequestRepository.findById(id).get()
        .getOtherReservations();
    List<OtherReservationDto> otherReservationDtos = new ArrayList<>();
    for (OtherReservation otherReservation : otherReservations) {
      otherReservationDtos.add(otherReservationMapper.otherReservationToOtherReservationDto(otherReservation));
    }
    return otherReservationDtos;
  }

  @Override
  public void saveOtherReservation(OtherReservationDto otherReservationsDto, Long missionRequestId) {
    Optional<MissionRequest> missionRequest = missionRequestRepository.findById(missionRequestId);
    if (missionRequest.isPresent()) {
      OtherReservation savedOtherReservation = otherReservationRepository.save
          (otherReservationMapper.otherReservationDtoToOtherReservation(otherReservationsDto));
      if (otherReservationsDto.getId() == null)
        missionRequest.get().getOtherReservations().add(savedOtherReservation);
    }
  }

  @Override
  public void deleteOtherReservation(Long id) {
    otherReservationRepository.deleteById(id);
  }

  @Override
  public ResultListWrapper<OtherReservationDto> getOtherReservationPage(OtherReservationFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig) {
    Specification<OtherReservation> specification = Specification.where(
        new EntitySpecification<>(this.getOtherReservationSpecification(filter), specificationConfig));
    List<OtherReservation> otherReservations = otherReservationRepository.findAll(specification, pageRequest).getContent();
    List<OtherReservationDto> otherReservationsDto =
        otherReservations.stream().map(otherReservationMapper::otherReservationToOtherReservationDto).toList();
    Long count = otherReservationRepository.count(specification);
    return new ResultListWrapper<>(count, otherReservationsDto);
  }

  private OtherReservationSpecification getOtherReservationSpecification(OtherReservationFilterDto filter) {
    return new OtherReservationSpecification(new ArrayList<>(filter.getMissionRequestId()));
  }
}
