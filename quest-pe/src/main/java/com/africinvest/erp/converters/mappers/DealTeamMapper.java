package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.DealTeam;
import com.africinvest.erp.dto.deal.DealTeamDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class})

public interface DealTeamMapper {


  @Mapping(target = "office", ignore = true)
  DealTeamDto dealTeamToDealTeamDto(DealTeam dealTeam);


  @Mapping(target = "office", ignore = true)
  DealTeam dealTeamDtoToDealTeam(DealTeamDto dto);

}
