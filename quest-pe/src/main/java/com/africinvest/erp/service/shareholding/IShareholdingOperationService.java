package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingStat;
import com.africinvest.erp.dto.shareholding.AddNewOperationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.SharePercentageExceeded;
import org.springframework.transaction.annotation.Transactional;

public interface IShareholdingOperationService {

  @Transactional
  void addOperation(Long entityId, AddNewOperationDto AddNewOperationDto,
      AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException, SharePercentageExceeded;

  void calculateStockStats(ShareholdingEvent eventToSave, ShareholdingStat stat, ShareholdingEvent lastEvent, Double amount);
}
