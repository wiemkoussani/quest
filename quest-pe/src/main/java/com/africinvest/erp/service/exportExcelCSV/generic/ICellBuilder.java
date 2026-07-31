package com.africinvest.erp.service.exportExcelCSV.generic;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import java.util.List;

public interface ICellBuilder<T> {
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto);
  public List<String> createCellsValue(T entity, List<ExportVisibilityDto> exportVisibilityListDto);
}
