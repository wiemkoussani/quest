package com.africinvest.integration.affinity;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.exception.DealLifeCycleNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IDynamicDealLifeCycleAffinityService {

  @Transactional
  SMRResponseDto submitDynamicStatusModificationRequestAffinity(Long dealId, Long requestedStatusId,
      ChecklistDataDto checklistDataDto)
      throws DealNotFoundException, UserNotFoundException, DealLifeCycleNotFoundException;

}
