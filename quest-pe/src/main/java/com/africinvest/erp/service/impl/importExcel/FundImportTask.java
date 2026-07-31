package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.IFundImport;
import java.io.File;
import java.io.IOException;

public class FundImportTask implements Runnable {

  private static IFundImport iFundImport;

  private File file;

  private AIUser user;

  public FundImportTask(File file, IFundImport fundImportInstance, AIUser user) {
    super();
    this.file = file;
    iFundImport = fundImportInstance;
    this.user = user;
  }

  @Override
  public void run() {
    try {
      iFundImport.importFunds(file, user);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
