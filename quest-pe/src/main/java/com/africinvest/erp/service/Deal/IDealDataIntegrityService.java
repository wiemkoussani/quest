package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.workflow.SMRResponseDto;

public interface IDealDataIntegrityService {

  void setMissingFields(Long dealId, Long requestedStatusId, SMRResponseDto result);
}
