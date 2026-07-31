package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.ImportNotificationUtilService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DynamicErrorHandlingImpl implements IDynamicErrorHandling {

  private final ImportNotificationUtilService notificationUtil;


  public void handleError(ImportErrorInfo importErrorInfo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    String colName = importErrorInfo.getColName();
    String cellValue = importErrorInfo.getCellValue();
    ImportErrorType errorType = importErrorInfo.getErrorType();
    int row = importErrorInfo.getImportInfo().getRowNum();
    int cell = importErrorInfo.getImportInfo().getCellNum();
    if (importErrorInfo.getImportInfo().isDynamic()) {
      ImportErrorDto error = new ImportErrorDto(colName, cellValue, errorType, row + 1, cell);
      importErrorInfo.getImportInfo().getErrorsList().add(error);
    } else {
      this.notificationUtil.sendErrorNotification(colName, importErrorInfo.getImportInfo()
          .getImportType(), errorType, row, cell, importErrorInfo.getImportInfo().getUser());
    }
  }
}
