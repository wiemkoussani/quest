package com.africinvest.erp.dto.exportCSVExcel.events;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EventsExportDto implements IExport<Object, ExportVisibilityDto> {
  Object filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
