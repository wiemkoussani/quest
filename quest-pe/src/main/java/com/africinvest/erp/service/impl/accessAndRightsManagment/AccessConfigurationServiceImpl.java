package com.africinvest.erp.service.impl.accessAndRightsManagment;

import com.africinvest.erp.converters.mappers.AccessRightConfigurationMapper;
import com.africinvest.erp.domain.parameter.BehavioralConfiguration;
import com.africinvest.erp.domain.parameter.IPAddressRestrictionConfiguration;
import com.africinvest.erp.dto.configuration.BehavioralConfigurationDto;
import com.africinvest.erp.dto.configuration.IPAddressRestrictionConfigurationDto;
import com.africinvest.erp.repository.parameter.BehavioralConfigurationRepository;
import com.africinvest.erp.repository.parameter.IPAddressRestrictionConfigurationRepository;
import com.africinvest.erp.service.accessAndRightsManagment.IAccessConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessConfigurationServiceImpl implements IAccessConfigurationService {

  private final AccessRightConfigurationMapper accessRightConfigurationMapper;
  private final IPAddressRestrictionConfigurationRepository ipAddressRestrictionConfigurationRepository;
  private final BehavioralConfigurationRepository behavioralConfigurationRepository;


  @Override
  public void saveIPAddressRestrictionConfiguration(
      IPAddressRestrictionConfigurationDto configdto) {
    IPAddressRestrictionConfiguration config =
        accessRightConfigurationMapper.ipAddressRestrictionConfigurationDtoToIPAddressRestrictionConfiguration(
            configdto);
    ipAddressRestrictionConfigurationRepository.save(config);
  }

  @Override
  public IPAddressRestrictionConfigurationDto getIPAddressRestrictionConfiguration() {
    IPAddressRestrictionConfigurationDto dto = new IPAddressRestrictionConfigurationDto();
    IPAddressRestrictionConfiguration config = ipAddressRestrictionConfigurationRepository.findTopByOrderByIdDesc();
    if (config != null) {
      dto = accessRightConfigurationMapper.ipAddressRestrictionConfigurationToIPAddressRestrictionConfigurationDto(
          config);
    }
    return dto;
  }

  @Override
  public void saveBehavioralConfiguration(BehavioralConfigurationDto configdto) {
    BehavioralConfiguration config =
        accessRightConfigurationMapper.behavioralConfigurationDtoToBehavioralConfiguration(
            configdto);
    behavioralConfigurationRepository.save(config);
  }

  @Override
  public BehavioralConfigurationDto getBehavioralConfiguration() {
    BehavioralConfigurationDto dto = new BehavioralConfigurationDto();
    BehavioralConfiguration config = behavioralConfigurationRepository.findTopByOrderByIdDesc();
    if (config != null) {
      dto = accessRightConfigurationMapper.behavioralConfigurationToBehavioralConfigurationDto(
          config);
    }
    return dto;
  }
}
