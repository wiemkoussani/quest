package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.IInvestorImport;
import java.io.File;
import java.io.IOException;

@SuppressWarnings("unused")
public class InvestorImportTask implements Runnable {

  private static IInvestorImport iInvestorImport;

  private File file;

  private AIUser user;

  public InvestorImportTask(File file, IInvestorImport iInvestorImportInstance, AIUser user) {
    super();
    this.file = file;
    this.user = user;
    iInvestorImport = iInvestorImportInstance;

  }

  @Override
  public void run() {
    try {
      iInvestorImport.importInvestors(this.file, this.user);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
