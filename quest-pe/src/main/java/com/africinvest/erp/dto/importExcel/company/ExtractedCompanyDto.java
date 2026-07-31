package com.africinvest.erp.dto.importExcel.company;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedCompanyDto {

  private CompanyAndDealDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
