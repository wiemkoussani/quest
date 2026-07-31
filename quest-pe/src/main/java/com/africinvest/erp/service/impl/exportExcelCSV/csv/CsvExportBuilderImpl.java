package com.africinvest.erp.service.impl.exportExcelCSV.csv;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CsvExportBuilderImpl implements IExportBuilder {

  private Map<String, String> columnVisibilityMapForHeaders;

  public CsvExportBuilderImpl() {
    this.columnVisibilityMapForHeaders = new HashMap<>();
  }

  @Override
  public List<ExportVisibilityDto> sanitizePicturesFromExportVisibilityList(List<ExportVisibilityDto> exportVisibilityListDto) {

    return exportVisibilityListDto.stream()
        .filter(dto -> dto.getHeaderKey() == null || !dto.getHeaderKey().contains("PROFILE_PICTURE"))
        .toList();
  }

  @Override
  public List<String> getVisibleCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {

    return exportVisibilityListDto.stream()
        .filter(exportVisibilityDto -> !exportVisibilityDto.getIsColumnInvisible())
        .map(ExportVisibilityDto::getTranslatedHeader)
        .toList();
  }

  @Override
  public void AddCellValue(
      String cellValue, String headerKey, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Boolean isCellInvisible;
    Optional<ExportVisibilityDto> exportVisibilityDtoOptional =
        exportVisibilityDtoList.stream()
            .filter(exportVisibilityDto -> exportVisibilityDto.getHeaderKey().equals(headerKey))
            .findFirst();
    if (exportVisibilityDtoOptional.isEmpty()) {
      return;
    }
    isCellInvisible = exportVisibilityDtoOptional.get().getIsColumnInvisible();
    if (Boolean.TRUE.equals(isCellInvisible)) {
      return;
    }
    columnVisibilityMapForHeaders.put(headerKey, cellValue);
  }


  @Override
  public void AddCellValueByFieldName(
      String cellValue, String fieldName, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Boolean isCellInvisible;
    Optional<ExportVisibilityDto> exportVisibilityDtoOptional =
        exportVisibilityDtoList.stream()
            .filter(exportVisibilityDto -> exportVisibilityDto.getFieldName().equals(fieldName))
            .findFirst();
    if (exportVisibilityDtoOptional.isEmpty()) {
      return;
    }
    isCellInvisible = exportVisibilityDtoOptional.get().getIsColumnInvisible();
    if (Boolean.TRUE.equals(isCellInvisible)) {
      return;
    }
    columnVisibilityMapForHeaders.put(fieldName, cellValue);
  }


  @Override
  public List<String> getVisibleCellsValue(List<ExportVisibilityDto> exportVisibilityDtoList) {
    List<String> visibleCellsList = new ArrayList<>();
    exportVisibilityDtoList.forEach(
        exportVisibilityDto -> {
          if (Boolean.FALSE.equals(exportVisibilityDto.getIsColumnInvisible())) {
            visibleCellsList.add(
                columnVisibilityMapForHeaders.get(exportVisibilityDto.getHeaderKey()));
          }
        });

    this.cleanMap();
    return visibleCellsList;
  }

  @Override
  public List<String> getVisibleCellsValueByFieldName(List<ExportVisibilityDto> exportVisibilityDtoList) {
    List<String> visibleCellsList = new ArrayList<>();
    exportVisibilityDtoList.forEach(
        exportVisibilityDto -> {
          if (Boolean.FALSE.equals(exportVisibilityDto.getIsColumnInvisible())) {
            visibleCellsList.add(
                columnVisibilityMapForHeaders.get(exportVisibilityDto.getFieldName()));
          }
        });

    this.cleanMap();
    return visibleCellsList;
  }


  private void cleanMap() {
    columnVisibilityMapForHeaders = new HashMap<>();
  }
}
