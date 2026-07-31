package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeUserMembershipDto {

  private Long membershipId;

  private AIUserDto user;

  private boolean permanent;

  private boolean voting;

  private ParameterDto exCommitteeTitle;

  private ParameterDto committeeType;

  public CommitteeUserMembershipDto() {

  }

  public CommitteeUserMembershipDto(AIUserDto user) {
    this.user = user;
  }
}
