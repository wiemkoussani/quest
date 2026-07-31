package com.africinvest.erp.dto.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportNotificationInfo {

  private String colName;
  private ImportTypeEnum importType;
  private ImportErrorType errorType;
  private int row;
  private int cell;
  private AIUser user;
}
