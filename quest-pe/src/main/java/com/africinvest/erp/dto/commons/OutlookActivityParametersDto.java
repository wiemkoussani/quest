package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OutlookActivityParametersDto {

  private List<ParameterDto> activityTypes;

  private List<AfricinvestEntityDto> activityOwnersList;

  private List<ContactNameDto> externalParticipantsList;

  private List<AIUserDto> internalParticipantsList;

  private List<AfricinvestEntityDto> relatedToList;

  public OutlookActivityParametersDto() {
    this.activityTypes = new ArrayList<ParameterDto>();
    this.activityOwnersList = new ArrayList<AfricinvestEntityDto>();
    this.externalParticipantsList = new ArrayList<ContactNameDto>();
    this.internalParticipantsList = new ArrayList<AIUserDto>();
    this.relatedToList = new ArrayList<AfricinvestEntityDto>();
  }
}
