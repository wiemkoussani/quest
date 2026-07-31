package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.workflow.WorkflowInstance;

public interface ICoInvDealService {

  void cloneCoinvDeal(Deal deal, WorkflowInstance workflowInstance, InvestmentEntity coInvestment);
}
