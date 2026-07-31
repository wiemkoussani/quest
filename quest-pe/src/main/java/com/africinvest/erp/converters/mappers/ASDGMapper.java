package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.ASDG;
import com.africinvest.erp.dto.esg.ASDGDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface ASDGMapper {


  public ASDG asdgDtoToASDG(ASDGDto dto);


  public ASDGDto asdgToASDGDto(ASDG dom);

}
