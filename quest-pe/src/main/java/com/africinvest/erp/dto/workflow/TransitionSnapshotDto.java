package com.africinvest.erp.dto.workflow;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransitionSnapshotDto {

  private Long id;

  private Date creationDate;

  private List<TransitionItemDto> transitionItemList;

  private StatusGroupDto statusGroup;

  public TransitionSnapshotDto() {
    this.transitionItemList = new ArrayList<>();
  }
}
