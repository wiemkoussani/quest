package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.importExcel.IFundCashFlowValuationImport;
import java.io.File;
import java.io.IOException;

public class FundCashFlowImportTask implements Runnable {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.FUNDCASHFLOW;
  private static IFundCashFlowValuationImport iFundCashFlowValuationImport;

  private File file;

  private AIUser user;

  public FundCashFlowImportTask(File file, IFundCashFlowValuationImport iFundCashFlowInstance,
      AIUser user) {
    super();
    this.file = file;
    this.user = user;
    iFundCashFlowValuationImport = iFundCashFlowInstance;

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
