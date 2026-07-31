package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.EconomicPerformanceMapper;
import com.africinvest.erp.domain.grantManagement.EconomicPerformance;
import com.africinvest.erp.dto.grantmanagement.EconomicPerformanceDto;
import com.africinvest.erp.repository.grantmanagement.EconomicPerformanceRepository;
import com.africinvest.erp.service.grantmanagement.IEconomicPerformanceService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EconomicPerformanceServiceImpl implements IEconomicPerformanceService {

  private final EconomicPerformanceRepository economicPerformanceRepository;
  private final EconomicPerformanceMapper economicPerformanceMapper;

  @Override
  public EconomicPerformanceDto getEconomicPerformance(Long id) {
    EconomicPerformance economicPerformance = findById(id);
    return economicPerformanceMapper.economicPerformancetoEconomicPerformanceDto(economicPerformance);
  }

  private EconomicPerformance findById(Long id) {
    return economicPerformanceRepository.findById(id).orElse(null);
  }
}
