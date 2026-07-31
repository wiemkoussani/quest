package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeMeetingParameters {

  private List<CountryDto> countries;

  private List<CommitteeParticipantDto> lastCommitteeMembershipConfigUsers;

  private List<AIUserDto> users;

  private List<ParameterDto> commiteeTypes;

  private List<ParameterDto> committeeLocations;

  private List<CommitteeDecisionParameterDto> committeeDecisions;

  private List<ParameterDto> mainReasons;

  public CommitteeMeetingParameters() {
    this.countries = new ArrayList<CountryDto>();
    this.users = new ArrayList<AIUserDto>();
    this.commiteeTypes = new ArrayList<ParameterDto>();
    this.committeeLocations = new ArrayList<ParameterDto>();
    this.lastCommitteeMembershipConfigUsers = new ArrayList<>();
    this.committeeDecisions = new ArrayList<>();
    this.mainReasons = new ArrayList<>();
  }
}
