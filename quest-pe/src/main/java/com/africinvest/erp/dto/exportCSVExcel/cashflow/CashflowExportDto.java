package com.africinvest.erp.dto.exportCSVExcel.cashflow;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.fund.FundCashflowFilterDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CashflowExportDto implements IExport<FundCashflowFilterDto, ExportVisibilityDto> {
  FundCashflowFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
