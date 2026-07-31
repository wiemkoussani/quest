package com.africinvest.erp.dto.committee;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PresenceFormTopicDto {

  private Long id;

  private Boolean signature;

  private Boolean approved;

  private CommitteeTopicDto committeeTopic;

  private PresenceFormDto presenceForm;

  private boolean deleted;

  public PresenceFormTopicDto() {
  }
}
