package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.RiskLevels;
import com.africinvest.erp.dto.esg.RiskLevelsDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})
public interface RiskLevelsMapper {

  RiskLevels riskLevelsDtoToRiskLevels(RiskLevelsDto riskLevelsDto);

  RiskLevelsDto riskLevelsToRiskLevelsDto(RiskLevels riskLevels);
}
