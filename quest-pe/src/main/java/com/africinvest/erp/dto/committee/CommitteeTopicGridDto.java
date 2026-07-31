package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeTopicGridDto {

  private Long id;

  private Date date;

  private List<CommitteeTopicDto> topics = new ArrayList<CommitteeTopicDto>();

  private ParameterDto committeeType;

  public CommitteeTopicGridDto() {
    this.topics = new ArrayList<>();
  }
}
