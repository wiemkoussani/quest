package com.africinvest.erp.service.roleBasedAccessManagemet;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;

public interface IRoleBasedAccessManagementTasksService {

  void createConfigurationTask(Long entityId,
                               DynamicRoleBasedAccessConfigurationDto configurationDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;

  void createDealConfigurationTask(Long dealId,
                                   DynamicRoleBasedAccessConfigurationDto configurationDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;

  void createDealDocumentConfigurationTask(Long dealId,
                                           FundDocumentAccessConfigDto configurationDto)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;
}
