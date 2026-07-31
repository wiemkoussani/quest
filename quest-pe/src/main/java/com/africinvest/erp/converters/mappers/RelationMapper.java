package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.dto.crm.RelationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class, ParameterMapper.class, AfricinvestEntityMapper.class})
public interface RelationMapper {

  Relation relationDtoToRelation(RelationDto relationDto);

  RelationDto relationToRelationDto(Relation relation);
}
