package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.commons.ChangingStatusFieldsDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IDealFieldsValidationService {

  public ChangingStatusFieldsDto getFieldValidationToChangeDealStatus(Long dealId)
      throws DealNotFoundException;

  public void saveFieldToChangeDealStatus(ChangingStatusFieldsDto dto)
      throws DealNotFoundException, CompanyNotFoundException;
}
