package com.africinvest.erp.dto.ImportTaskAndMatching;

import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportMatchingDto {

  private Long id;

  private String name;

  private ImportTypeEnum type;

  private List<String> selectedSheets;

  private List<String> selectedFileColumns;

  private List<String> selectedTemplateColumns;

  private List<String> allFileSheetsAndColumns;
}
