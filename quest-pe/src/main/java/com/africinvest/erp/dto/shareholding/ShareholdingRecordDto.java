package com.africinvest.erp.dto.shareholding;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingRecordDto {

  private Long id;

  private ShareholderDto2 shareholder;

  private ShareholdingEventDto shareholdingEvent;

  private Double numberOfShares;

  private Double sharesPercentage;

  private Long eventId;

  private List<ShareholdingRecordDto> children;

  public ShareholdingRecordDto() {
    this.children = new ArrayList<>();
  }

}
