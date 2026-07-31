package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.APS;
import com.africinvest.erp.domain.esg.APSItem;
import com.africinvest.erp.domain.esg.APSValuation;
import com.africinvest.erp.dto.esg.APSDto;
import com.africinvest.erp.dto.esg.APSItemDto;
import com.africinvest.erp.dto.esg.APSValuationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface APSMapper {


  APSDto apsToAPSDto(APS aps);


  APS apsDtoToAPS(APSDto apsDto);


  APSValuationDto apsValuationToAPSValuationDto(APSValuation apsVal);


  APSValuation apsValuationDtoToAPSValuation(APSValuationDto dto);


  APSItemDto apsItemToAPSItemDto(APSItem apsItem);


  APSItem apsItemDtoToAPSItem(APSItemDto dto);

}
