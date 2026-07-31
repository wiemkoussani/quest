package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingImportPayload {

  private List<Shareholder> shareholders;

  private List<ShareholdingEvent> shareholdingEvents;
  ;

  public ShareholdingImportPayload() {
    this.shareholders = new ArrayList<>();
    this.shareholdingEvents = new ArrayList<>();
  }

  public ShareholdingImportPayload(List<Shareholder> shareholders,
      List<ShareholdingEvent> shareholdingEvents) {
    this.shareholders = shareholders;
    this.shareholdingEvents = shareholdingEvents;
  }
}
