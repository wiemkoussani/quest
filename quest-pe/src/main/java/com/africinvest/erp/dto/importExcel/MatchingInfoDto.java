package com.africinvest.erp.dto.importExcel;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchingInfoDto {

  private Long fileId;
  private Long templateId;
  private String type;
  private List<String> selectedSheets;
  private List<String> selectedFileColumns;
  private List<String> selectedTemplateColumns;
}
