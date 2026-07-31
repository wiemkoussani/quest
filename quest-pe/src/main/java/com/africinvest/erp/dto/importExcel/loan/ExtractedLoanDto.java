package com.africinvest.erp.dto.importExcel.loan;

import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedLoanDto {

  private LoanSimulationVariationDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
