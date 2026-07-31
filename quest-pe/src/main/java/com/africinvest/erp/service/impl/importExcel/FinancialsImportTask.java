package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.IFinancialsImport;
import java.io.File;

public class FinancialsImportTask implements Runnable {

  private static IFinancialsImport iFinancialsImport;

  private File file;

  private AIUser user;

  public FinancialsImportTask(File file, IFinancialsImport iFinancialsImportInstance, AIUser user) {
    super();
    this.file = file;
    iFinancialsImport = iFinancialsImportInstance;
    this.user = user;

  }

  @Override
  public void run() {
    iFinancialsImport.importFinancials(this.file, this.user);

  }

}
