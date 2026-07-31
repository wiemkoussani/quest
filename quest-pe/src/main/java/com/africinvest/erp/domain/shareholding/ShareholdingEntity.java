package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;

public interface ShareholdingEntity {

  Long getId();

  AfricinvestEntityEnumType getEntityType();

  AfricinvestEntitySummary getSummary();

  List<Shareholder> getShareholders(String name);

  void setShareholders(List<Shareholder> shareholders, String name);

  List<ShareholdingEvent> getShareholdingEvents(String name);

  void setShareholdingEvents(List<ShareholdingEvent> shareholdingEvents, String name);
}
