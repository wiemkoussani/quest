package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusGroupDto {

  private Long id;
  private List<StatusDto> status;
  private StatusDto first;

  public StatusGroupDto() {
    this.status = new ArrayList<>();
  }
}
