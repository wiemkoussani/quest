package com.africinvest.erp.dto.importExcel.fund;

import com.africinvest.erp.dto.fund.FundDto;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedFundDto {

  private FundDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
