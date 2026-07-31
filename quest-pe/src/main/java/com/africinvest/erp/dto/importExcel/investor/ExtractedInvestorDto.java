package com.africinvest.erp.dto.importExcel.investor;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedInvestorDto {

  private InvestorDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
