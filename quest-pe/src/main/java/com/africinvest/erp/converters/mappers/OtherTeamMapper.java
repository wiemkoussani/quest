package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.userManagement.OtherTeam;
import com.africinvest.erp.dto.team.OtherTeamDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface OtherTeamMapper {

  OtherTeam otherTeamDtoToOtherTeam(OtherTeamDto otherTeamDto);

  OtherTeamDto otherTeamToOtherTeamDto(OtherTeam otherTeam);
}
