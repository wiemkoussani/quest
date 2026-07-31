package com.africinvest.erp.dto.exportCSVExcel.Investors;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvestorsExportDto implements IExport<InvestorFilterDto, ExportVisibilityDto> {
  InvestorFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
