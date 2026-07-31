package com.africinvest.erp.dto.importExcel.deal;

import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedDealDto {

  private CompanyDealTeamWrapperDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
