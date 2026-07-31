package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.RiskRating;
import com.africinvest.erp.dto.esg.RiskRatingDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})
public interface RiskRatingMapper {

  RiskRatingDto riskRatingToRiskRatingDto(RiskRating riskRating);

  RiskRating riskRatingDtoToRiskRating(RiskRatingDto riskRatingDto);
}
