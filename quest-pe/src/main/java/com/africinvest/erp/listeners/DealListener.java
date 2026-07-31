package com.africinvest.erp.listeners;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityListenerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.PostUpdate;

@Component
public class DealListener {
  private static IDealOpportunityListenerService dealOpportunityService;

  @Autowired
  public void setDealOpportunityService(IDealOpportunityListenerService dealOpportunityService) {
    DealListener.dealOpportunityService = dealOpportunityService;
  }

  @PostUpdate
  public void onPostUpdate(Deal deal) {
    dealOpportunityService.updateDealsOpportunity(deal);
  }

}
