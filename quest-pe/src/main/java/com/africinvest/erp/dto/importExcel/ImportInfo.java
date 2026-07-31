package com.africinvest.erp.dto.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportInfo {

  private ImportTypeEnum importType;
  private boolean dynamic;
  private List<ImportErrorDto> errorsList;
  private int rowNum;
  private int cellNum;
  private AIUser user;
}
