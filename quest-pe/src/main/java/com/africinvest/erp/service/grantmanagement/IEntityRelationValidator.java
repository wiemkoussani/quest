package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;

public interface IEntityRelationValidator {
  boolean testAllEntitiesRelationValidation(String filePath, GrantStatusEnum status);

}
