package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;

import java.security.Principal;
import java.util.List;

public interface IDealProcessStatusService {
  public void submitStatusModificationRequest(Long dealId, DealStatusEnum requestedStatus,
                                              String reasonOfRejection,
                                              Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException;

  public void exitDeadStatus(Long dealId)
      throws DealNotFoundException, OperationNotPermittedException;

  public void goToAndBackFromOnHoldStatus(Long id, boolean action, String reasonOfRejection,
                                          List<OtherTeamDto> teams)
      throws DealNotFoundException, OperationNotPermittedException;


  public void goToAndBackFromDeadStatus(Long dealId, boolean b, String reasonOfRejection,
                                        List<OtherTeamDto> teams)
      throws DealNotFoundException, OperationNotPermittedException;

  CompanyStatusEnum getCompanyStaus(Long id);


}
