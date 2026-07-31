package com.africinvest.erp.service.impl.dealAndCompany;

import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CompanyStatusUpdateTask implements Runnable {

  private IDynamicDealLifeCycleService dynamicDealLifeCycleService;

  @Override
  public void run() {
    dynamicDealLifeCycleService.updateCompanyStatusForAllCompanies();

  }
}
