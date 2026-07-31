package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import java.util.List;

import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DealExportDto implements IExport<DealFilterDto, ExportVisibilityDto> {
  DealFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
