package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.dto.shareholding.ShareholdingEventDto;
import com.africinvest.erp.dto.shareholding.ShareholdingRecordDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IShareholdingRecordService {

  @Transactional
  ShareholdingTableDto editRecord(Long entityId, ShareholdingRecordDto shareholdingRecordDto,
                                  AfricinvestEntityEnumType entityType) throws DealNotFoundException, CompanyNotFoundException;

  @Transactional
  ShareholdingTableDto editAmount(Long dealId, Long eventId, ShareholdingEventDto eventReq,
                                  AfricinvestEntityEnumType entityType) throws DealNotFoundException, CompanyNotFoundException;
}
