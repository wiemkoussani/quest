package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.dto.crm.RelationDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class, ParameterMapper.class, FundMapper.class})

public interface ContactRelationMapper {


  public RelationDto relationToRelationDto(Relation relation);


  public Relation relationDtoToRelation(RelationDto dto);

}
