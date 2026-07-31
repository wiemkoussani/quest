package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.io.File;

public interface IFinancialsImport {

  public void importFinancials(File file, AIUser user);

}
