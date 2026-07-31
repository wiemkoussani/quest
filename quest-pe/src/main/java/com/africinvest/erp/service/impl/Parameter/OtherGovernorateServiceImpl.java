package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.DelegationMapper;
import com.africinvest.erp.converters.mappers.OtherGovernorateMapper;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.parameter.OtherGovernorateRepository;
import com.africinvest.erp.service.Parameter.IOtherGovernorateService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@Service
public class OtherGovernorateServiceImpl implements IOtherGovernorateService {

  private OtherGovernorateRepository otherGovernorateRepository;

  private OtherGovernorateMapper otherGovernorateMapper;

  private LocationRepository locationRepository;
  private DelegationMapper delegationMapper;

  public List<OtherGovernorateDto> getAllGovernorates() {
    List<OtherGovernorateDto> governorates = new ArrayList<OtherGovernorateDto>();
    for (OtherGovernorate element : otherGovernorateRepository.findByActiveTrueOrderBySortRankAsc()) {
      governorates.add(otherGovernorateMapper.otherGovernorateToOtherGovernorateDto(element));
    }
    return governorates;
  }

  @Override
  public void saveGovernorate(OtherGovernorateDto otherGovernorateDto) {
    List<Delegation> savedDelegations = new ArrayList<>();
    OtherGovernorate otherGovernorate = otherGovernorateMapper.otherGovernorateDtoToOtherGovernorate(otherGovernorateDto);
    if (!otherGovernorateDto.getDelegations().isEmpty()) {
      List<Delegation> delegationGroupDetails = otherGovernorateDto.getDelegations().stream().map(delegationDto -> {
        Delegation delegation = new Delegation();
        delegation = delegationMapper.delegationDtoToDelegation(delegationDto);
        delegation.setDelegationGroup(delegationDto.getDelegationGroup());

        return delegation;
      }).toList();

      savedDelegations = (List<Delegation>) locationRepository.saveAll(delegationGroupDetails);
    }
    otherGovernorate.setDelegations(savedDelegations);
    otherGovernorate.setActive(true);
    locationRepository.save(otherGovernorate);
  }
}
