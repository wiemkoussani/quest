package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.esg.Visit;
import com.africinvest.erp.dto.esg.VisitDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class})
public interface VisitMapper {

  VisitDto visitToVisitDto(Visit visit);

  Visit visitDtoToVisit(VisitDto visitDto);
}
