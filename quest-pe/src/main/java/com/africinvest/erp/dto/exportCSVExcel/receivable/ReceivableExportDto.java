package com.africinvest.erp.dto.exportCSVExcel.receivable;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReceivableExportDto implements IExport<ReceivableFilterDto, ExportVisibilityDto> {
  ReceivableFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
