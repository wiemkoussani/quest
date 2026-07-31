package com.africinvest.erp.service.impl.exportExcelCSV.company;

import com.africinvest.erp.dto.company.CompanySummaryGridDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyCellBuilder implements ICellBuilder<CompanySummaryGridDto> {

  public static final String NAME = "COMPANY.TABLE.NAME";
  public static final String SHORT_NAME = "COMPANY.TABLE.SHORT_NAME";
  public static final String COUNTRY = "COMPANY.TABLE.COUNTRY";
  public static final String CATEGORY = "COMPANY.TABLE.CATEGORY";

  private final IExportBuilder csvExportBuilder;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }


  @Override
  public List<String> createCellsValue(
      CompanySummaryGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForName(entity, exportVisibilityListDto);
    createCellForShortName(entity, exportVisibilityListDto);
    createCellForCountry(entity, exportVisibilityListDto);
    createCellForCategory(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForShortName(
      CompanySummaryGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getShortName() != null ? entity.getShortName() : "";
    this.csvExportBuilder.AddCellValue(value, SHORT_NAME, exportVisibilityListDto);
  }

  private void createCellForCategory(
      CompanySummaryGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getCategory() != null ? entity.getCategory().toString() : "";
    this.csvExportBuilder.AddCellValue(value, CATEGORY, exportVisibilityListDto);
  }

  private void createCellForName(
      CompanySummaryGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value = entity.getName() != null ? entity.getName() : "";
    this.csvExportBuilder.AddCellValue(value, NAME, exportVisibilityListDto);
  }

  private void createCellForCountry(
      CompanySummaryGridDto entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String value =
        entity.getFullAddress() != null && entity.getFullAddress().getCountry() != null ? entity.getFullAddress().getCountry().getName()
            : "";
    this.csvExportBuilder.AddCellValue(value, COUNTRY, exportVisibilityListDto);
  }
}
