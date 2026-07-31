package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PresenceFormDto {

  private Long id;

  private AIUserDto nonPermanentMember;

  private String privateEquityTitle;

  private ParameterDto exCommiteeTitle;

  private String topic;

  private String signature;

  private List<PresenceFormTopicDto> topics = new ArrayList<>();

  public PresenceFormDto() {
  }
}
