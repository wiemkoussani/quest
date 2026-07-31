package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.ManagementFeesMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.ManagementFeesConfigurationPerYear;
import com.africinvest.erp.dto.fund.ManagementFeesConfigurationDto;
import com.africinvest.erp.dto.fund.ManagementFeesWrapperDto;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.ManagementFeesConfigurationPerYearRepository;
import com.africinvest.erp.service.Fund.IManagementFeesConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ManagementFeesConfigurationServiceImpl implements IManagementFeesConfigurationService {


  private final FundRepository fundRepository;

  private final ManagementFeesMapper managementFeesMapper;

  private final ManagementFeesConfigurationPerYearRepository managementFeesConfigurationPerYearRepository;

  @Override
  public void saveConfigurations(ManagementFeesWrapperDto wrapperDto) {
    Fund fund = fundRepository.findById(wrapperDto.getFundId()).orElse(null);
    List<ManagementFeesConfigurationPerYear> configs = new ArrayList<>();
    for (ManagementFeesConfigurationDto dto : wrapperDto.getConfigurationsDto()) {
      ManagementFeesConfigurationPerYear config = managementFeesMapper
          .managementFeesConfigurationDtoToManagementFeesConfigurationPerYear(dto);
      config.setFund(fund);
      configs.add(config);
    }
    managementFeesConfigurationPerYearRepository.saveAll(configs);
  }

  @Override
  public List<ManagementFeesConfigurationDto> getConfigurationsByFund(Long fundId) {
    List<ManagementFeesConfigurationDto> dtos = new ArrayList<>();
    List<ManagementFeesConfigurationPerYear> configs = managementFeesConfigurationPerYearRepository
        .findByFundId(fundId);
    for (ManagementFeesConfigurationPerYear managementFeesConfigurationPerYear : configs) {
      dtos.add(
          managementFeesMapper.managementFeesConfigurationPerYearToManagementFeesConfigurationDto(
              managementFeesConfigurationPerYear));
    }
    return dtos;
  }

}
