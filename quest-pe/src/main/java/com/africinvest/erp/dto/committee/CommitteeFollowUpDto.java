package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.FollowUpStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeFollowUpDto {

  private Long id;


  private String discussion;

  private String comment;

  private AIUserDto owner;

  private List<DocumentDto> attachement;

  private FollowUpStatusEnum status;

  private List<AIUserDto> owners = new ArrayList<>();

  /*private Integer reminderBefore;*/

  private CommitteeTopicDto committeeTopic;

  private List<ActionFollowUpDto> actionsFollowUp = new ArrayList<>();

  private CommitteeDecisionParameterDto committeeDecision;

  private List<ParameterDto> mainReasons;

  private String detailedReason;

  private Long committeeId;

  private ParameterDto committeeType;


  private Date date;

  private Long permissionLevel = 0L;


  public CommitteeFollowUpDto() {
    this.attachement = new ArrayList<DocumentDto>();
  }

}
