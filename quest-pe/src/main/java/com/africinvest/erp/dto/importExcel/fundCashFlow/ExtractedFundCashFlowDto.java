package com.africinvest.erp.dto.importExcel.fundCashFlow;

import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedFundCashFlowDto {

  private FundCashflowDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
