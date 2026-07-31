package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.CellTypeEnum;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.company.ICompanyExportService;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyExportImpl implements ICompanyExportService {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.COMPANY;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  public static final int TEMPLATE_HEADER_WIDTH = 5000;
  public static final int START_ROWS = 2;
  public static final int MERGE_COLUMN_OFFSET = 2;

  private final IDataValidationService dataValidationService;
  private final IExportParametersService exportParametersService;
  private final TemplateGenerationServiceImpl templateGenerationService;

  @Value("${application.client}")
  private String client;


  @Override
  public DocumentDto exportCompanyTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createCompanyParamSheet(workbook);
    this.createCompanySheet(workbook);
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createCompanyParamSheet(Workbook workbook) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createCompanySheet(Workbook workbook) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> companyTemplateHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
    companyTemplateHeaders.add(new TemplateHeader("", false, CellTypeEnum.STRING));
    List<TemplateHeader> dealTemplateHeaders = TemplateExportHeaderUtils.getCompanyDealHeaders(
        client);
    List<TemplateHeader> templateHeaders = Stream.concat(
        companyTemplateHeaders.stream(), dealTemplateHeaders.stream()).toList();
    List<String> companyHeaders = TemplateExportHeaderUtils.getHeaders(companyTemplateHeaders);
    List<String> dealHeaders = TemplateExportHeaderUtils.getHeaders(dealTemplateHeaders);
    this.createCompanyDealHeader(sheet, workbook, companyHeaders.size(), dealHeaders.size());
    templateGenerationService.createTemplateHeader(sheet, 1, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), TEMPLATE_HEADER_WIDTH);
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    for (int i = START_ROWS; i < MAX_ROWS; i++) {
      templateGenerationService.formatRow(sheet, i, importTypeEnum, client, dvHelper,
          templateHeaders, unlockedCell, dateCellStyle);
    }
  }

  private void createCompanyDealHeader(Sheet sheet, Workbook workbook, int companyHeadersSize,
      int dealHeadersSize) {
    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, companyHeadersSize - MERGE_COLUMN_OFFSET));
    sheet.addMergedRegion(
        new CellRangeAddress(0, 0, companyHeadersSize, companyHeadersSize + dealHeadersSize - 1));
    CellStyle style = templateGenerationService.createMergedGrayStyle(workbook);
    Row row = sheet.createRow(0);
    Cell companyCell = row.createCell(0);
    companyCell.setCellValue("Company");
    companyCell.setCellStyle(style);
    Cell dealCell = row.createCell(companyHeadersSize);
    dealCell.setCellValue("Deal");
    dealCell.setCellStyle(style);
  }
}
