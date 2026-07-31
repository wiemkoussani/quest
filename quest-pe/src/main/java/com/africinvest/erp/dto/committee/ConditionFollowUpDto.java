package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConditionFollowUpDto {

  private Long id;

  private String condition;

  private ParameterDto status;

  private CommitteeFollowUpDto committeeFollowUp;

  private List<AIUserDto> owners;

  private String comment;

  public ConditionFollowUpDto() {
    this.owners = new ArrayList<>();
  }

}
