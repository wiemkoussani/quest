package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.FollowUpStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ActionFollowUpDto {

  private Long id;

  private String action;

  private Date initialDate;

  private Date updatedDate;

  private FollowUpStatusEnum status;

  private CommitteeFollowUpDto committeeFollowUp;

  private List<AIUserDto> owners;

  private Integer reminderBefore;

  private String comment;

  public ActionFollowUpDto() {
    this.owners = new ArrayList<>();
  }
}
