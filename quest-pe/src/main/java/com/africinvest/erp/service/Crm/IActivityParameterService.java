package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.crm.ActivityParametersDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IActivityParameterService {

  @Transactional
  ActivityParametersDto getActivityParameters();

  @Transactional
  List<ContactNameDto> getExternalParticipantsList();

  @Transactional
  List<AIUserDto> getInternalParticipantsList();

  @Transactional
  List<AfricinvestEntityDto> getRelatedToList();

  @Transactional
  List<AfricinvestEntityDto> getActivityOwnersList();

  List<ParameterDto> getActivityType();
}
