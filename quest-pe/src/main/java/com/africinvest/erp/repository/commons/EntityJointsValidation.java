package com.africinvest.erp.repository.commons;

import com.africinvest.utils.EntityJointsValidationResult;

public interface EntityJointsValidation<T> {

  public EntityJointsValidationResult checkEntityJoints(Class<T> entity, Long entityId);

}
