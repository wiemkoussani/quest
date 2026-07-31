package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.ICompanyImport;
import java.io.File;
import java.io.IOException;

public class CompanyImportTask implements Runnable {

  private static ICompanyImport iCompanyImport;

  private File file;

  private AIUser user;

  public CompanyImportTask(File file, ICompanyImport companyImportInstance, AIUser user) {
    super();
    this.file = file;
    iCompanyImport = companyImportInstance;
    this.user = user;
  }

  @Override
  public void run() {
    try {
      iCompanyImport.importCompanies(this.file, this.user);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
