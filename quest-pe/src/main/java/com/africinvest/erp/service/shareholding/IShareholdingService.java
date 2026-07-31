package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IShareholdingService {

  ShareholdingTableDto getEntityShareholding(Long entityId, Integer revisionId,
                                             AfricinvestEntityEnumType entityType, boolean isLastEventOnly, String name)
      throws DealNotFoundException, CompanyNotFoundException;


  ShareholdingTableDto getEntityShareholding(Long entityId, AfricinvestEntityEnumType entityType,
                                             Long eventId, String name) throws DealNotFoundException, CompanyNotFoundException;
}
