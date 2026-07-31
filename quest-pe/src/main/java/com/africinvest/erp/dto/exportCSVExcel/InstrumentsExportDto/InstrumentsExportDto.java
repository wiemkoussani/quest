package com.africinvest.erp.dto.exportCSVExcel.InstrumentsExportDto;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InstrumentsExportDto implements IExport<InstrumentsFilterDto, ExportVisibilityDto> {
  InstrumentsFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
