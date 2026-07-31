package com.africinvest.erp.service.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingEntity;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.dto.shareholding.ShareholderDto2;
import com.africinvest.erp.dto.shareholding.ShareholdingEventDto;
import com.africinvest.erp.dto.shareholding.ShareholdingRecordDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

public interface IShareholdingEventService {

  void doTheHorizontalCalculation(ShareholdingEntity entity, ShareholdingEvent shareholdingEvent);

  void calculateTotalAndSharesPercentage(ShareholdingEvent shareholdingEvent);

  Map<ShareholdingEventDto, Map<Long, List<ShareholdingRecordDto>>> extractChildrenPercentagesByEvent(
      Map<Long, List<ShareholderDto2>> shareholdersOfAShareholder,
      List<ShareholdingEventDto> events);

  List<ShareholdingEvent> getAllShareholdingEventsByEntityAndCaptableName(ShareholdingEntity entity,
      Integer revisionId, String name);

  @Transactional
  ShareholdingTableDto deleteEvent(Long dealId, Long eventToRemoveId,
      AfricinvestEntityEnumType entityType, String name)
      throws DealNotFoundException, CompanyNotFoundException;

}
