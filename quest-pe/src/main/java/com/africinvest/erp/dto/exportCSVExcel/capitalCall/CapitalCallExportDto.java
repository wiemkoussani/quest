package com.africinvest.erp.dto.exportCSVExcel.capitalCall;

import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CapitalCallExportDto
    implements IExport<CapitalCallAndDistFilter, ExportVisibilityDto> {
  CapitalCallAndDistFilter filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
