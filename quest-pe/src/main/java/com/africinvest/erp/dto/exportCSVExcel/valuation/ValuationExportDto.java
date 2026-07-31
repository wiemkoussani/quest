package com.africinvest.erp.dto.exportCSVExcel.valuation;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.fund.ValuationFilterDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ValuationExportDto implements IExport<ValuationFilterDto, ExportVisibilityDto> {
  ValuationFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
