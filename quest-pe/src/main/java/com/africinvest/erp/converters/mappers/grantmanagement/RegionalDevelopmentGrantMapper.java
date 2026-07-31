package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.RegionalDevelopmentGrant;
import com.africinvest.erp.dto.grantmanagement.RegionalDevelopmentGrantDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentMapper.class, ParameterMapper.class, PromoterMapper.class, ProjectMapper.class, InvestmentPlanMapper.class, FinancialPlanMapper.class, InfrastructureExpensesMapper.class, UnlockRequestHistoryMapper.class})
public interface RegionalDevelopmentGrantMapper {
  public RegionalDevelopmentGrant regionalDevelopmentGrantDtotoRegionalDevelopmentGrant(RegionalDevelopmentGrantDto regionalDevelopmentGrantDto);

  public RegionalDevelopmentGrantDto regionalDevelopmentGranttoRegionalDevelopmentGrantDto(RegionalDevelopmentGrant regionalDevelopmentGrant);

  public List<RegionalDevelopmentGrantDto> regionalDevelopmentGrantListtoRegionalDevelopmentGrantDtoList(List<RegionalDevelopmentGrant> regionalDevelopmentGrants);
}
