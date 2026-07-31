package com.africinvest.erp.service.Audit;

import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;

public interface IEntityAuditDynamicRoleBasedAccessConfigurationService {
  DynamicRoleBasedAccessConfigurationDto findEntityRoleBasedAccessConfigurationRevision(
      Long entityId, Integer revisionNumber);

  DynamicRoleBasedAccessConfigurationDto getDealRoleBasedAccessConfigurationRevision(Long entityId,
                                                                                     Integer revisionNumber);

}
