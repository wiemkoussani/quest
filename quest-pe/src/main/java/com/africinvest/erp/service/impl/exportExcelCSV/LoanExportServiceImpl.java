package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.ILoanExportService;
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
public class LoanExportServiceImpl implements ILoanExportService {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.PORTFOLIO_LOAN;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  private static final int numberOfSchedules = (int) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MERGED_REGION_SIZE);
  public static final int HEADER_COLUMN_WIDTH = 5000;
  public static final int MIN_ROWS = 2;

  private final IDataValidationService dataValidationService;

  private final TemplateGenerationServiceImpl templateGenerationService;
  private final IExportParametersService exportParametersService;
  @Value("${application.client}")
  private String client;

  public DocumentDto exportLoanTemplate(ImportTypeEnum importType) {
    String type = (String) ImportUtils.getImportInfo(importType, ImportInfoEnum.TEMPLATE_TYPE);
    assert type != null;
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createLoanParamSheet(workbook, importType);
    this.createLoanSheet(workbook, importType);
    String templateName = (String) ImportUtils.getImportInfo(importType,
        ImportInfoEnum.TEMPLATE_NAME);
    return templateGenerationService.exportTemplate(templateName, type, workbook);
  }

  private void createLoanParamSheet(Workbook workbook, ImportTypeEnum importType) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importType, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createLoanSheet(Workbook workbook, ImportTypeEnum importType) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importType, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> infoTemplateHeaders = TemplateExportHeaderUtils.getLoansInfoHeaders(importType);
    List<TemplateHeader> scheduleTemplateHeaders = TemplateExportHeaderUtils.getLoansSchedulesHeaders();
    List<TemplateHeader> templateHeaders = Stream.concat(infoTemplateHeaders.stream(),
        scheduleTemplateHeaders.stream()).toList();
    List<String> infoHeaders = TemplateExportHeaderUtils.getHeaders(infoTemplateHeaders);
    List<String> headers = TemplateExportHeaderUtils.getHeaders(templateHeaders);
    List<String> numericHeaders = TemplateExportHeaderUtils.getNumericCellsHeaders(templateHeaders);
    List<String> negativeNumericHeaders = TemplateExportHeaderUtils.getNegativeNumericCellsHeaders(
        templateHeaders);
    List<String> dateHeaders = TemplateExportHeaderUtils.getDateCellsHeaders(templateHeaders);
    this.createLoanHeader(sheet, workbook, infoTemplateHeaders.size(),
        scheduleTemplateHeaders.size());
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    CellStyle unlockedCellStyle = templateGenerationService.createUnlockedCellStyle(workbook);
    CellStyle centerCellStyle = templateGenerationService.createCenterStyle(workbook);
    templateGenerationService.createTemplateHeader(sheet, 1, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), HEADER_COLUMN_WIDTH);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    int scheduleNumberColNum = headers.indexOf("Nb");
    for (int i = MIN_ROWS; i < MAX_ROWS + 2; i++) {
      templateGenerationService.unlockCells(sheet, i, headers.size(), unlockedCellStyle);
      this.setLoanScheduleNumbers(sheet.getRow(i), i - 1, scheduleNumberColNum, centerCellStyle);
      for (String numericHeader : numericHeaders) {
        templateGenerationService.setNumericCell(sheet, dvHelper, headers, numericHeader, i,i);
      }
      for (String negativeHeader : negativeNumericHeaders) {
        templateGenerationService.setNegNumericCell(sheet, dvHelper, headers, negativeHeader, i,i);
      }
      for (String dateHeader : dateHeaders) {
        templateGenerationService.setDateCellStyle(sheet, dateCellStyle, headers, dateHeader, i);
      }
      if ((i - 1) % numberOfSchedules == 1) {
        this.setLoanInfoMergedCells(sheet, i, infoHeaders);
        for (Map.Entry<String, String> entry : dataValidationService.getLoanDropdownHeadersWithAddressList(importType)
            .entrySet()) {
          templateGenerationService.setAddressList(sheet, dvHelper, headers, entry.getKey(),
              entry.getValue(), i,i);
        }
        Map<String, List<String>> dropdownHeadersWithIndirectAddressList = dataValidationService.getLoanDropdownHeadersWithIndirectAddressList(
            importType);
        for (Map.Entry<String, List<String>> entry : dropdownHeadersWithIndirectAddressList.entrySet()) {
          templateGenerationService.setAddressList(sheet, dvHelper, headers, entry.getKey(),
              templateGenerationService.generateIndirectFormula(headers, entry.getValue(), i,null), i,i);
        }
      }
    }
  }

  private void createLoanHeader(Sheet sheet, Workbook workbook, int infoHeadersSize,
      int scheduleHeadersSize) {
    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, infoHeadersSize - 1));
    sheet.addMergedRegion(
        new CellRangeAddress(0, 0, infoHeadersSize, infoHeadersSize + scheduleHeadersSize - 1));
    CellStyle style = templateGenerationService.createMergedGrayStyleWithBorder(workbook);
    Row row = sheet.createRow(0);
    Cell infoCell = row.createCell(0);
    infoCell.setCellValue("Loan Info");
    infoCell.setCellStyle(style);
    Cell scheduleCell = row.createCell(infoHeadersSize);
    scheduleCell.setCellValue("Loan Schedule");
    scheduleCell.setCellStyle(style);
  }

  private void setLoanInfoMergedCells(Sheet sheet, int rowNumber, List<String> headers) {
    for (String header : headers) {
      sheet.addMergedRegion(new CellRangeAddress(rowNumber, rowNumber + numberOfSchedules - 1,
          headers.indexOf(header), headers.indexOf(header)));
    }
  }

  private void setLoanScheduleNumbers(Row row, int rowNumber, int cellNumber,
      CellStyle centerCellStyle) {
    while (rowNumber > numberOfSchedules) {
      rowNumber = rowNumber - numberOfSchedules;
    }
    Cell cell = row.getCell(cellNumber);
    cell.setCellStyle(centerCellStyle);
    cell.setCellValue(rowNumber);
  }
}
