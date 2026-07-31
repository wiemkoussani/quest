package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.StatusGroup;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.service.Deal.IDealStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealStatusServiceImpl implements IDealStatusService {

  @Override
  public Status getStatus(DealDto dealDto, WorkflowDefinition lastWorkflowDefinition) {
    StatusGroup statusGroup = lastWorkflowDefinition.getStatusGroup();
    Status initStat = statusGroup.getFirst();
    Status givenStat = statusGroup.getStatus().stream()
        .filter(status -> status.getLabel().equals(dealDto.getStatus())).findFirst()
        .orElse(null);
    if (!initStat.getLabel().equals(dealDto.getStatus()) && givenStat != null) {
      initStat = givenStat;
    }
    return initStat;
  }

}
