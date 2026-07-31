package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicValidationRequestFactoryWrapper {

  private AIUser validator;

  private Status requestedStatus;

  private DynamicStatusModificationRequest request;

  private Deal deal;

  private AIUser createdBy;

  public DynamicValidationRequestFactoryWrapper(AIUser validator, Status requestedStatus,
      DynamicStatusModificationRequest request, Deal deal, AIUser user) {
    this.validator = validator;
    this.requestedStatus = requestedStatus;
    this.request = request;
    this.deal = deal;
    this.createdBy = user;
  }
}
