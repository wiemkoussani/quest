package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.IImpactESGImport;
import java.io.File;

public class ImpactESGImportTask implements Runnable {

  private static IImpactESGImport iImpactESGImport;

  private File file;

  private AIUser user;

  public ImpactESGImportTask(File file, IImpactESGImport iImpactESGImportInstance, AIUser user) {
    super();
    this.file = file;
    this.user = user;
    iImpactESGImport = iImpactESGImportInstance;

  }

  @Override
  public void run() {
    iImpactESGImport.importImpacts(this.file, this.user);

  }
}
