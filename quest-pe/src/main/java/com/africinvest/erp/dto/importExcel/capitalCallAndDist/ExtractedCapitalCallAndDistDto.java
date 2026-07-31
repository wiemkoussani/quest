package com.africinvest.erp.dto.importExcel.capitalCallAndDist;

import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtractedCapitalCallAndDistDto {

  private CapitalCallAndDistDto entity;
  private int row;
  private List<ImportErrorDto> errors;
}
