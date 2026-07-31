package com.africinvest.erp.service.roleBasedAccessManagemet;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;

public interface IRoleBasedAccessManagementConfigurationService {
  void saveEntityRoleBasedConfiguration(Long entityId,
                                        DynamicRoleBasedAccessConfigurationDto configurationDto);

  DynamicRoleBasedAccessConfigurationDto getEntityRoleBasedAccessConfiguration(Long entityId);

  void saveDealRoleBasedConfiguration(Long dealId,
                                      DynamicRoleBasedAccessConfigurationDto configurationDto);

  DynamicRoleBasedAccessConfigurationDto getDealRoleBasedAccessConfiguration(Long dealId);
}
