package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("unused")
@Component
@RequiredArgsConstructor
public class ImportParameters {

  private final IDynamicErrorHandling errorHandler;
  private final ParameterRepository parameterRepository;
  private final ImportCheckDataService importCheckDataservice;

  public Double getNumValue(ImportErrorInfo errorInfo, Double cellNumberValue)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (cellValue != null && !cellValue.trim().isEmpty() && cellNumberValue == null) {
      errorInfo.setErrorType(ImportErrorType.NUMBER);
      errorHandler.handleError(errorInfo);
    }
    return cellNumberValue;
  }

  public void checkRequiredFields(ImportErrorInfo errorInfo, List<String> requiredHeaders)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (requiredHeaders != null && requiredHeaders.contains(errorInfo.getColName())
        && cellValue != null && cellValue.trim().isEmpty()) {
      errorInfo.setErrorType(ImportErrorType.REQUIRED);
      errorHandler.handleError(errorInfo);
    }
  }

  public boolean getBooleanValueDefaultFalse(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (cellValue.trim().isEmpty()) {
      return false;
    } else {
      if (cellValue.equals("No")) {
        return false;
      } else if (cellValue.equals("Yes")) {
        return true;
      } else {
        errorInfo.setErrorType(ImportErrorType.INVALID);
        errorHandler.handleError(errorInfo);
        return false;
      }
    }
  }

  public Boolean getBooleanValue(ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    String cellValue = errorInfo.getCellValue();
    if (cellValue.trim().isEmpty() || cellValue.equals("N/A")) {
      return null;
    } else if (cellValue.equals("No")) {
      return false;
    } else if (cellValue.equals("Yes")) {
      return true;
    } else {
      errorInfo.setErrorType(ImportErrorType.INVALID);
      errorHandler.handleError(errorInfo);
      return null;
    }
  }

  public Parameter getParameter(ParameterTypeEnum parameterTypeEnum, ImportErrorInfo errorInfo)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    List<Parameter> internalSectors = parameterRepository.findParameterByValueAndTypeAndActiveTrue(
        errorInfo.getCellValue(), parameterTypeEnum);
    return importCheckDataservice.checkArraySize(errorInfo, internalSectors.size())
        ? internalSectors.get(0) : null;
  }
}
