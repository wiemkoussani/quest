package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.io.File;

public interface IImpactESGImport {

  public void importImpacts(File file, AIUser user);
}
