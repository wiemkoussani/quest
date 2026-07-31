package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.EconomicPerformance;
import com.africinvest.erp.dto.grantmanagement.EconomicPerformanceDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentMapper.class, ParameterMapper.class, PromoterMapper.class, ProjectMapper.class, InvestmentPlanMapper.class, FinancialPlanMapper.class, UnlockRequestHistoryMapper.class})
public interface EconomicPerformanceMapper {
  public EconomicPerformance economicPerformanceDtotoEconomicPerformance(EconomicPerformanceDto economicPerformanceDto);

  public EconomicPerformanceDto economicPerformancetoEconomicPerformanceDto(EconomicPerformance economicPerformance);

  public List<EconomicPerformanceDto> economicPerformanceListtoEconomicPerformanceDtoList(List<EconomicPerformance> economicPerformances);
}
