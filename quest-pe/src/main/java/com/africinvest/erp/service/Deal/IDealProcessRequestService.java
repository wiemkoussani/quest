package com.africinvest.erp.service.Deal;

import com.africinvest.erp.enumerations.RequestInformationType;
import com.africinvest.erp.exception.*;

import java.security.Principal;

public interface IDealProcessRequestService {

  public void validateRequest(Long id, Principal principal)
      throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException;

  public void rejectRequest(Long id, String message, Principal principal)
      throws ValidationRequestNotFoundException,
      OperationNotPermittedException, OperationNotAuthorizedException, UserNotFoundException;


  public void archiveValidationRequestAndMoreInformationRequest(Long reqId,
                                                                RequestInformationType requestType,
                                                                Boolean changeToCurrentTask)
      throws ValidationRequestNotFoundException, MoreInformationRequestNotFoundException;


  public Long getCurrentTasks(Principal priciple) throws UserNotFoundException;

}
