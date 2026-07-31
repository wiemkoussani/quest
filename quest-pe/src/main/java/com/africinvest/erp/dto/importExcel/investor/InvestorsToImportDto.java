package com.africinvest.erp.dto.importExcel.investor;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvestorsToImportDto {

  private Long templateId;
  private Long fileId;
  private List<ExtractedInvestorDto> entities;
  private List<EnabledEntity> enabledEntities;
  private List<String> selectedSheets;
  private List<String> selectedColumns;

}
