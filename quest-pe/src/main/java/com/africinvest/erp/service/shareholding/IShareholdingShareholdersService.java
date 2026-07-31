package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.dto.shareholding.AddNewShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.ShareholderAlreadyExistException;
import org.springframework.transaction.annotation.Transactional;

public interface IShareholdingShareholdersService {

  @Transactional
  void saveShareholder(Long entityId, AddNewShareholderDto addNewShareholderReq,
                       AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException, ShareholderAlreadyExistException;

  ShareholdingTableDto deleteShareholder(Long entityId, Long shareholderToRemoveId,
                                         AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException;
}
