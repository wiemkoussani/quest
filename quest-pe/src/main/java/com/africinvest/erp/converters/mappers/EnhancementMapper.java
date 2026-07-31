package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.Enhancement;
import com.africinvest.erp.dto.commons.EnhancementDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class})

public interface EnhancementMapper {


  public EnhancementDto enhancementToEnhancementDTo(Enhancement enhancement);


  public Enhancement enhancementDtoToEnhancement(EnhancementDto enhancementDto);

}
