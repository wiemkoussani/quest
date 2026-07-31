package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.deal.DealSnapshotDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeTopicDto {

  private Long id;

  private String topic;

  private String description;

  private DealSnapshotDto deal;

  private List<ActionFollowUpDto> actionsFollowUp = new ArrayList<>();

  private List<ConditionFollowUpDto> conditionsFollowUp = new ArrayList<>();


  private CompanyShortNameDto relatedTo;

  public CommitteeTopicDto() {
  }

  public CommitteeTopicDto(DealSnapshotDto deal) {
    this.deal = deal;
  }
}
