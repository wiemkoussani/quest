package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import java.io.File;
import java.io.IOException;

public class FundValuationImportTask implements Runnable {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.VALUATION;
  private static IFundCashFlowValuationImport iFundCashFlowValuationImport;

  private File file;

  private AIUser user;

  public FundValuationImportTask(File file, IFundCashFlowValuationImport iFundCashFlowValuationInstance,
      AIUser user) {
    super();
    this.file = file;
    this.user = user;
    iFundCashFlowValuationImport = iFundCashFlowValuationInstance;

  }

  @Override
  public void run() {
    try {
      Object ImportTypeEnum;
      iFundCashFlowValuationImport.importFundCashFlows(this.file, this.user, importTypeEnum);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

}
