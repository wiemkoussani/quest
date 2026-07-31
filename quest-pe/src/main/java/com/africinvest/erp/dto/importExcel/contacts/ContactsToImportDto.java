package com.africinvest.erp.dto.importExcel.contacts;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContactsToImportDto {

  private Long templateId;
  private Long fileId;
  private List<ExtractedContactDto> entities;
  private List<EnabledEntity> enabledEntities;
  private List<String> selectedSheets;
  private List<String> selectedColumns;
}

