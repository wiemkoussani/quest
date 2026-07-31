package com.africinvest.erp.service.exportExcelCSV.generic;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import java.util.List;

public interface IExportBuilder {

  List<ExportVisibilityDto> sanitizePicturesFromExportVisibilityList(List<ExportVisibilityDto> exportVisibilityListDto);

  List<String> getVisibleCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto);

  void AddCellValue(
      String cellValue, String headerKey, List<ExportVisibilityDto> exportVisibilityDtoList);

  void AddCellValueByFieldName(
      String cellValue, String fieldName, List<ExportVisibilityDto> exportVisibilityDtoList);

  List<String> getVisibleCellsValue(List<ExportVisibilityDto> exportVisibilityDtoList);

  List<String> getVisibleCellsValueByFieldName(List<ExportVisibilityDto> exportVisibilityDtoList);
}
