package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.exception.AccessRightsException;
import com.africinvest.erp.exception.AlreadyExistException;
import com.africinvest.erp.exception.BooleanException;
import com.africinvest.erp.exception.IncorrectException;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import java.io.IOException;

public interface IDynamicErrorHandling {

  void handleError(ImportErrorInfo importErrorInfo)
      throws InvalidContentException, MandatoryFieldException,
      NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException;
}
