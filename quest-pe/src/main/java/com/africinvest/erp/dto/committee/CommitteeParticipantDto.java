package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeParticipantDto {

  private Long id;

  private AIUserDto user;

  private boolean permanent;
  private boolean newUser;


  public CommitteeParticipantDto(AIUserDto user, boolean permanent) {
    this.user = user;
    this.permanent = permanent;
  }

  public CommitteeParticipantDto() {
  }
}
