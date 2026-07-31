package com.africinvest.erp.service.Fund;

import com.africinvest.utils.EntityJointsValidationResult;

public interface IFundShareholdingCheckService {
  public EntityJointsValidationResult checkFundShareholdingEntityJoints(Long fundShareholdingId);

}
