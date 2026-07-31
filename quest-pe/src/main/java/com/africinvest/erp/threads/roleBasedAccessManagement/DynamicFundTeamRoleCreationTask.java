package com.africinvest.erp.threads.roleBasedAccessManagement;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;

public class DynamicFundTeamRoleCreationTask implements Runnable {

  private static IRoleBasedAccessManagementService roleBasedAccessManagementService;

  private Fund fund;

  public DynamicFundTeamRoleCreationTask(Fund fund,
                                         IRoleBasedAccessManagementService roleBasedAccessManagementService) {
    super();
    this.fund = fund;
    this.roleBasedAccessManagementService = roleBasedAccessManagementService;
  }

  @Override
  public void run() {
    roleBasedAccessManagementService.generateDynamicFundTeamOnCreation(fund);
  }

}
