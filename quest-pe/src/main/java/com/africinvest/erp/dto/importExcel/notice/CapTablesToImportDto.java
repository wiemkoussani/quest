package com.africinvest.erp.dto.importExcel.notice;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.capTable.ExtractedCapTableDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CapTablesToImportDto {

  private Long templateId;
  private Long fileId;
  private List<ExtractedCapTableDto> entities;
  private List<EnabledEntity> enabledEntities;
}
