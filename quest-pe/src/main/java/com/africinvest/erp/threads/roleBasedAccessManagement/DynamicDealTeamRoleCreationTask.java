package com.africinvest.erp.threads.roleBasedAccessManagement;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;

public class DynamicDealTeamRoleCreationTask implements Runnable {

  private static IRoleBasedAccessManagementService roleBasedAccessManagementService;

  private Deal deal;

  public DynamicDealTeamRoleCreationTask(Deal deal,
                                         IRoleBasedAccessManagementService roleBasedAccessManagementService) {
    super();
    this.deal = deal;
    this.roleBasedAccessManagementService = roleBasedAccessManagementService;
  }

  @Override
  public void run() {
    roleBasedAccessManagementService.generateDynamicDealTeamOnCreation(deal);
  }
}
