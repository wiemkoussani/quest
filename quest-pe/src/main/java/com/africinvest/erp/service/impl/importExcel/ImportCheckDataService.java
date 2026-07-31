package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class ImportCheckDataService {


  private final IDynamicErrorHandling errorHandler;

  public boolean checkArraySize(ImportErrorInfo errorInfo, int arraySize)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (arraySize == 0) {
      errorInfo.setErrorType(ImportErrorType.NOTFOUND);
      errorHandler.handleError(errorInfo);
      return false;
    } else if (arraySize > 1) {
      errorInfo.setErrorType(ImportErrorType.NOTUNIQUE);
      errorHandler.handleError(errorInfo);
      return false;
    } else {
      return true;
    }
  }

  public boolean checkNumeric(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    if (StringUtils.isNumeric(errorInfo.getCellValue())) {
      return true;
    } else {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
      return false;
    }
  }
}
