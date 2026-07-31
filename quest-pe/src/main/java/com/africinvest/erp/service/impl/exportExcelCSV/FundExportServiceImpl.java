package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.IExportParametersService;
import com.africinvest.erp.service.exportExcelCSV.fund.IFundExportService;
import com.africinvest.utils.ImportUtils;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundExportServiceImpl implements IFundExportService {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.FUND;
  public static final int MAX_ROWS = (int) ImportUtils.getImportInfo(importTypeEnum,
      ImportInfoEnum.MAX_ROWS);
  public static final int FUND_SHEET_COLUMN_WIDTH = 5000;

  private final IDataValidationService dataValidationService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final IExportParametersService exportParametersService;

  @Value("${application.client}")
  private String client;

  @Override
  public DocumentDto exportFundTemplate() {
    String type = (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_TYPE);
    Workbook workbook = templateGenerationService.createWorkbook(type);
    this.createFundParamSheet(workbook);
    this.createFundSheet(workbook);
    return templateGenerationService.exportTemplate(
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.TEMPLATE_NAME), type,
        workbook);
  }

  private void createFundParamSheet(Workbook workbook) {
    Map<String, List<String>> params = exportParametersService.generateParamsMapByType(importTypeEnum, client);
    Sheet sheet = templateGenerationService.createParamSheet(workbook, "ParamSheet");
    templateGenerationService.addParameters(workbook, sheet, params);
  }

  private void createFundSheet(Workbook workbook) {
    Sheet sheet = templateGenerationService.createTemplateSheet(workbook,
        (String) ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.SHEET_NAME));
    List<TemplateHeader> templateHeaders = dataValidationService.getTemplateHeaders(importTypeEnum);
    templateGenerationService.createTemplateHeader(sheet, 0, templateHeaders,
        templateGenerationService.createCenterCellStyle(workbook), FUND_SHEET_COLUMN_WIDTH);
    CellStyle unlockedCell = templateGenerationService.createUnlockedCellStyle(workbook);
    CellStyle dateCellStyle = templateGenerationService.createDateCellStyle(workbook);
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    for (int i = 1; i < MAX_ROWS; i++) {
      templateGenerationService.formatRow(sheet, i, importTypeEnum, client, dvHelper,
          templateHeaders,
          unlockedCell, dateCellStyle);
    }
  }
}
