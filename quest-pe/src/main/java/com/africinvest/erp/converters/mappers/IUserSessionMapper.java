package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.userManagement.UserSession;
import com.africinvest.erp.dto.userManagement.UserSessionDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class})
public interface IUserSessionMapper {

  UserSessionDto toUserSessionDto(UserSession userSession);

  List<UserSessionDto> toUserSessionDtos(List<UserSession> userSessions);

}
