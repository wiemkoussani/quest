package com.africinvest.erp.dto.exportCSVExcel.fees;

import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class FeesHistoryExportDto implements IExport<FeesFilterDto, ExportVisibilityDto> {
  FeesFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
