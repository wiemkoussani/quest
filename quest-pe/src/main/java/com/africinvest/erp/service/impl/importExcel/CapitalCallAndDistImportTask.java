package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.ICapitalCallAndDistImport;
import java.io.File;
import java.io.IOException;

public class CapitalCallAndDistImportTask implements Runnable {

  private static ICapitalCallAndDistImport iCapitalCallAndDistImport;

  private File file;

  private AIUser user;

  @Override
  public void run() {
    try {
      iCapitalCallAndDistImport.importCapitalCallAndDist(this.file, this.user);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

}
