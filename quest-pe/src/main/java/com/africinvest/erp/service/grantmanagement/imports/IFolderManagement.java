package com.africinvest.erp.service.grantmanagement.imports;

import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportedFolderTypeEnum;
import java.util.Set;

public interface IFolderManagement {

  ImportedFolderTypeEnum getFolderType(GrantStatusEnum status);

  String getFolderName(GrantStatusEnum status);

  Set<String> findMissingFilesIfExists(GrantStatusEnum status);

}
