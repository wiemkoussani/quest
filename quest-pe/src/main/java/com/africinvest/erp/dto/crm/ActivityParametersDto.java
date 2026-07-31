package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityParametersDto {

  private List<ParameterDto> activityTypes = new ArrayList<ParameterDto>();

  private List<ContactNameDto> externalParticipantsList = new ArrayList<ContactNameDto>();

  private List<AIUserDto> internalParticipantsList = new ArrayList<AIUserDto>();

  private List<AfricinvestEntityDto> activityOwnersList = new ArrayList<AfricinvestEntityDto>();

}
