package com.africinvest.erp.service.Deal;

import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;

public interface IManualTaskService {


  public void createDeleteManualTask(Long dealId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;

  public void createDeleteDocumentManualTask(Long documentId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;

}
