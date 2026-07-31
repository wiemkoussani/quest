package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.enumerations.DealViewVisibility;
import java.util.Map;

public interface IDealValidationService {

  public Boolean checkDealNameExistence(DealNameCheckDto dealNameCheckDto);

  Boolean checkFollowOnInvestment(DealNameCheckDto dealNameCheckDto);

  String checkFollowOnInvestmentWorkflow(DealNameCheckDto dealNameCheckDto);

  public Boolean checkUpdateOperationAccessForCurrentUser(Long dealId);

  public Boolean isDealOwnerUpdatable(Long dealId);

  public Map<String, Boolean> verifyDealAndCompanyExistence(Long dealId, Long companyId);

  DealViewVisibility checkDealViewVisibility(Long dealId);


}
