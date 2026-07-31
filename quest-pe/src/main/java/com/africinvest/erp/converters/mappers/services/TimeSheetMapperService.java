package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TimeSheetMapperService {

  @Autowired
  SessionBean sessionBean;
  @Autowired
  private AIUserMapper aiUserMapper;

  @Named("getTimeSheetCollaborator")
  public AIUser getTimeSheetCollaborator(AIUserDto aiUserDto) {
    if (aiUserDto != null) {
      return aiUserMapper.aiUserDtoToAIUser(aiUserDto);
    } else {
      return sessionBean.getUser();
    }
  }
}
