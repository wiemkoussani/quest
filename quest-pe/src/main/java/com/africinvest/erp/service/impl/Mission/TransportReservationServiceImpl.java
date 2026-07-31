package com.africinvest.erp.service.impl.Mission;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.mission.TransportReservationMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.mission.TransportReservation;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.dto.mission.TransportReservationDto;
import com.africinvest.erp.dto.mission.TransportReservationFilterDto;
import com.africinvest.erp.repository.mission.MissionRequestRepository;
import com.africinvest.erp.repository.mission.TransportReservationRepository;
import com.africinvest.erp.repository.specification.TransportReservationSpecification;
import com.africinvest.erp.service.Mission.ITransportReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransportReservationServiceImpl implements ITransportReservationService {

  private final MissionRequestRepository missionRequestRepository;
  private final TransportReservationMapper transportReservationMapper;
  private final TransportReservationRepository transportReservationRepository;

  @Override
  public List<TransportReservationDto> getTransportReservations(MissionRequestDto missionRequest) {
    List<TransportReservation> transportReservations = missionRequestRepository.findById(
        missionRequest.getId()).get().getTransportReservations();
    List<TransportReservationDto> transportReservationDtos = new ArrayList<>();
    for (TransportReservation transportReservation : transportReservations) {
      transportReservationDtos.add(transportReservationMapper.transportReservationToTransportReservationDto(transportReservation));
    }
    return transportReservationDtos;
  }

  @Override
  public void deleteTransportReservation(Long id) {
    transportReservationRepository.deleteById(id);
  }

  @Override
  public void saveTransportReservation(
      TransportReservationDto transportReservationsDto, Long missionRequestId) {
    Optional<MissionRequest> missionRequest = missionRequestRepository.findById(missionRequestId);
    if (missionRequest.isPresent()) {
      TransportReservation savedTransportReservation = transportReservationRepository.save
          (transportReservationMapper.transportReservationDtoToTransportReservation(transportReservationsDto));
      if (transportReservationsDto.getId() == null)
        missionRequest.get().getTransportReservations().add(savedTransportReservation);
    }
  }

  @Override
  public ResultListWrapper<TransportReservationDto> getTransportReservationPage(TransportReservationFilterDto filter, PageRequest pageRequest, SpecificationConfig specificationConfig) {
    Specification<TransportReservation> specification = Specification.where(
        new EntitySpecification<>(this.getTransportReservationSpecification(filter), specificationConfig));
    List<TransportReservation> transportReservations = transportReservationRepository.findAll(specification, pageRequest).getContent();
    List<TransportReservationDto> transportReservationsDto =
        transportReservations.stream().map(transportReservationMapper::transportReservationToTransportReservationDto).collect(Collectors.toList());
    Long count = transportReservationRepository.count(specification);
    return new ResultListWrapper<>(count, transportReservationsDto);
  }

  private TransportReservationSpecification getTransportReservationSpecification(TransportReservationFilterDto filter) {
    return new TransportReservationSpecification(new ArrayList<>(filter.getMissionRequestId()));
  }

}
