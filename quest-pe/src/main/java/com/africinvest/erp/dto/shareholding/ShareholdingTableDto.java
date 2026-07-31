package com.africinvest.erp.dto.shareholding;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingTableDto {

  private List<ShareholderDto2> shareholders;

  private List<ShareholdingEventDto> events;

  public ShareholdingTableDto() {
    this.shareholders = new ArrayList<>();
    this.events = new ArrayList<>();
  }
}
