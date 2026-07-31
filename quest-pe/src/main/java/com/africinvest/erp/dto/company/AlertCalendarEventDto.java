package com.africinvest.erp.dto.company;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertCalendarEventDto {

  private String uid;

  private Integer sequence;

  public AlertCalendarEventDto(String uid, Integer sequence) {
    this.uid = uid;
    this.sequence = sequence;
  }
}
