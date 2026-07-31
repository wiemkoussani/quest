package com.africinvest.erp.service.Deal;

import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IDealProcessService {

  public Boolean obligatoryFieldsValidation(Long dealId, DealStatusEnum requestedStatus)
      throws DealNotFoundException;
}
