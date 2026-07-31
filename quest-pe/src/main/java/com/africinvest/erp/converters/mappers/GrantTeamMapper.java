package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.GrantTeam;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.dto.commons.MessageReceiverDto;
import com.africinvest.erp.dto.grantmanagement.GrantTeamDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class})
public interface GrantTeamMapper {

  @Mapping(target = "grantId", ignore = true)
  public  GrantTeamDto grantTeamToGrantTeamDto(GrantTeam team);

  public  GrantTeam grantTeamDtoToGrantTeam(GrantTeamDto team);
}
