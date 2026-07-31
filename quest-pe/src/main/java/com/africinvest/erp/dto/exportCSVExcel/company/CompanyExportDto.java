package com.africinvest.erp.dto.exportCSVExcel.company;

import com.africinvest.erp.dto.CompanySummaryFilterDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompanyExportDto implements IExport<CompanySummaryFilterDto, ExportVisibilityDto> {
  CompanySummaryFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
