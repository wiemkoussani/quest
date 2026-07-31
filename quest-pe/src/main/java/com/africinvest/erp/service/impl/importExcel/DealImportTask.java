package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.Deal.IDealImport;

import java.io.File;

public class DealImportTask implements Runnable {

  private static IDealImport iDealImport;

  private File file;

  private AIUser user;

  public DealImportTask(File file, IDealImport dealImportInstance, AIUser user) {
    super();
    this.file = file;
    iDealImport = dealImportInstance;
    this.user = user;

  }

  @Override
  public void run() {
    iDealImport.importDeals(this.file, this.user);
  }
}
