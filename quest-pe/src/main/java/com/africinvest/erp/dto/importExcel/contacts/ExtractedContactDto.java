package com.africinvest.erp.dto.importExcel.contacts;

import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedContactDto {

  private ContactDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
