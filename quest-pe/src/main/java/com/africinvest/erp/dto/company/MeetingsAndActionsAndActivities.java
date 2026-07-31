package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.fund.ActionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MeetingsAndActionsAndActivities {

  private List<ActivityDto> activities;

  private List<ActionDto> actions;

  private List<MeetingDto> meetings;

  public MeetingsAndActionsAndActivities() {
    this.activities = new ArrayList<ActivityDto>();
    this.actions = new ArrayList<ActionDto>();
    this.meetings = new ArrayList<MeetingDto>();
  }
}
