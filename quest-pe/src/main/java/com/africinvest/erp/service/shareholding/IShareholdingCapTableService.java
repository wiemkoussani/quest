package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.dto.shareholding.CapTableDTO;
import com.africinvest.erp.dto.shareholding.CapTableInfoDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IShareholdingCapTableService {

  Object getEntityCapTableInfosNames(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException;

  CapTableDTO getCapTable(Long dealId, String capTableName)
      throws DealNotFoundException, CompanyNotFoundException;

  void saveCapTableInfo(Long dealId, CapTableInfoDto addCapTableInfoReq)
      throws DealNotFoundException, CompanyNotFoundException;

  Object deleteCapTableInfo(Long dealId, String name)
      throws DealNotFoundException, CompanyNotFoundException;
}
