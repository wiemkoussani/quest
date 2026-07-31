package com.africinvest.erp.dto.exportCSVExcel.fees;

import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FeesExportDto implements IExport<FeesFilterDto, ExportVisibilityDto> {
  FeesFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
