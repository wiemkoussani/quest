package com.africinvest.erp.dto.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImportTempInfo {

  String sheetName;
  boolean dynamic;
  List<ImportErrorDto> errorsList;
  AIUser user;
}
