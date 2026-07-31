package com.africinvest.erp.dto.parameter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MeetingTypeDto {

  private boolean active;

  private Long id;

  private boolean identified;

  private boolean inPortfolio;

  private boolean exited;

  private boolean dead;

  private String value;

  private Integer sortRank;

  public MeetingTypeDto() {
  }
}
