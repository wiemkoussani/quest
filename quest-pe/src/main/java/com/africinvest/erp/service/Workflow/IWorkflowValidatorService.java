package com.africinvest.erp.service.Workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.DealTeamNotDefinedException;
import java.util.List;

public interface IWorkflowValidatorService {

  public List<AIUser> getValidatorsByDealAndRequestedStatus(Deal deal,
      DealStatusEnum requestedStatus)
      throws DealTeamNotDefinedException;

}
