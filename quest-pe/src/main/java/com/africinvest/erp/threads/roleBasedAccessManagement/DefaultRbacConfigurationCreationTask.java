package com.africinvest.erp.threads.roleBasedAccessManagement;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;

public class DefaultRbacConfigurationCreationTask implements Runnable {

  private static IRoleBasedAccessManagementService roleBasedAccessManagementService;

  private AfricinvestEntity entity;

  public DefaultRbacConfigurationCreationTask(AfricinvestEntity entity,
                                              IRoleBasedAccessManagementService roleBasedAccessManagementService) {
    super();
    this.entity = entity;
    this.roleBasedAccessManagementService = roleBasedAccessManagementService;
  }

  @Override
  public void run() {
    roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(entity);
  }
}
