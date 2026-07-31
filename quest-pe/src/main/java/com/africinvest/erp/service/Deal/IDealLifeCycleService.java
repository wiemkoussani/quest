package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.checklist.*;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;

import java.security.Principal;

public interface IDealLifeCycleService {


  public CheckListParametersDto getCheckListParameters(Long dealId) throws DealNotFoundException;

  public CheckListParametersDto getCheckListParametersByRequestId(Long requestId)
      throws ValidationRequestNotFoundException, DealNotFoundException;

  // -------------------------------------------------------------------------------------
  public void submitComplianceCheckList(Long dealId, DealStatusEnum requestedStatus,
      ComplianceCheckListDto complianceCheckList, Principal principal) throws DealNotFoundException,
      UserNotFoundException, StatusNotPermittedException, DealTeamNotDefinedException;

  public ComplianceCheckListDto getComplianceCheckList(Long checkListId)
      throws CheckListNotFoundException;

  public void submitSigingCheckList(Long dealId, DealStatusEnum requestedStatus,
      SigingCheckListDto sigingCheckList,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException;

  public SigingCheckListDto getSigingCheckList(Long checkListId) throws CheckListNotFoundException;

  public void submitDisbursementCheckList(Long dealId, DealStatusEnum requestedStatus,
      DisbursementCheckListDto disbursementCheckList, Principal principal)
      throws DealNotFoundException,
      UserNotFoundException, StatusNotPermittedException, DealTeamNotDefinedException;

  public DisbursementCheckListDto getDisbursementCheckList(Long checkListId)
      throws CheckListNotFoundException;

  public void submitExitCheckList(Long dealId, DealStatusEnum requestedStatus,
      ExitCheckListDto exitCheckList,
      Principal principal)
      throws DealNotFoundException, UserNotFoundException, StatusNotPermittedException,
      DealTeamNotDefinedException;

  public ExitCheckListDto getExitCheckList(Long checkListId) throws CheckListNotFoundException;

  // ---------------------------------------------------------------------------------------

  ;


  boolean isTransitionPermitted(Deal deal, DealStatusEnum status);

}
