package com.africinvest.erp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LongStringPair {

  private Long aLong;

  private String string;

  public LongStringPair() {
  }

  public LongStringPair(Long aLong, String string) {
    this.aLong = aLong;
    this.string = string;
  }
}
