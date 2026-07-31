package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.importExcel.IContactImport;
import java.io.File;
import java.io.IOException;

public class ContactImportTask implements Runnable {

  private static IContactImport iContactImport;

  private File file;

  private AIUser user;

  public ContactImportTask(File file, IContactImport iContactImportInstance, AIUser user) {
    super();
    this.file = file;
    iContactImport = iContactImportInstance;
    this.user = user;

  }

  @Override
  public void run() {
    try {
      iContactImport.importContacts(this.file, this.user);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

}
