package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.SheetColumnDto;
import com.africinvest.erp.service.exportExcelCSV.ILoanExportService;
import com.africinvest.erp.service.exportExcelCSV.IShareholdingExportService;
import com.africinvest.erp.service.exportExcelCSV.capitalCall.ICapitalCallAndDistExportService;
import com.africinvest.erp.service.exportExcelCSV.cashflow.ICashFlowValuationExportService;
import com.africinvest.erp.service.exportExcelCSV.company.ICompanyExportService;
import com.africinvest.erp.service.exportExcelCSV.contcts.IContactExportService;
import com.africinvest.erp.service.exportExcelCSV.deal.IDealExportService;
import com.africinvest.erp.service.exportExcelCSV.fund.IFundExportService;
import com.africinvest.erp.service.exportExcelCSV.investor.IInvestorExportService;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.importExcel.IDynamicFileImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportNotificationUtilService;
import com.africinvest.utils.ImportUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DynamicFileImportImpl implements IDynamicFileImport {

  private final IImportService importService;
  private final IContactExportService contactExportService;
  private final IFundExportService fundExportService;
  private final ICompanyExportService companyExportService;
  private final ICapitalCallAndDistExportService capitalCallAndDistExportService;
  private final TemplateGenerationServiceImpl templateGenerationService;
  private final ICashFlowValuationExportService cashFlowValuationExportService;
  private final ImportNotificationUtilService importNotificationUtilService;
  private final ILoanExportService loanExportService;
  private final IInvestorExportService investorExportService;
  private final IDealExportService dealExportService;
  private final IShareholdingExportService shareholdingExportService;

  public SheetColumnDto getSheetsAndColumnsFromFile(InputStream fileInputStream, int rowNumber)
      throws IOException, InvalidFormatException {
    SheetColumnDto sheetColumnDto = new SheetColumnDto();
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    for (int i = 0; i < Objects.requireNonNull(workbook).getNumberOfSheets(); i++) {
      if (!(workbook.isSheetHidden(i) || workbook.isSheetVeryHidden(i))) {
        Sheet sheet = workbook.getSheetAt(i);
        sheetColumnDto.getSheets().add(sheet.getSheetName());
        Row row = sheet.getRow(rowNumber);
        List<String> columnsNames = new ArrayList<>();
        if (row != null) {
          for (int col = 0; col < Objects.requireNonNull(row).getPhysicalNumberOfCells(); col++) {
            Cell cell = row.getCell(col);
            DataFormatter formatter = new DataFormatter();
            if (cell != null && cell.getCellTypeEnum().equals(CellType.STRING)
                && !formatter.formatCellValue(cell).trim().isEmpty()) {
              columnsNames.add(formatter.formatCellValue(cell));
            }
          }
        }
        sheetColumnDto.getColumns().put(sheet.getSheetName(), columnsNames);
      }
    }
    return sheetColumnDto;
  }

  public DocumentDto generateTemplateFromFile(ImportTypeEnum importType, InputStream fileInputStream, Long templateId,
      String sheetName, List<String> selectedSheets, List<String> selectedFileColumns,
      List<String> selectedTemplateColumns) throws IOException, InvalidFormatException, InterruptedException {
    DocumentDto template = this.getTemplateDocument(importType, templateId);
    InputStream templateInputStream = importService.getFileInputStream(template.getId());
    Workbook templateWorkbook = WorkbookFactory.create(templateInputStream);
    CellStyle unlockedStyle = templateGenerationService.createUnlockedCellStyle(templateWorkbook);
    Workbook fileWorkbook = WorkbookFactory.create(fileInputStream);
    for (String selectedSheet : selectedSheets) {
      Map<String, String> columnMatches = new LinkedHashMap<>();
      for (int i = 0; i < selectedFileColumns.size(); i++) {
        columnMatches.put(selectedTemplateColumns.get(i), selectedFileColumns.get(i));
      }
      ImportUtils.copyFileSheetContentToTemplateSheet(importType,
          ImportUtils.getSheetByName(fileWorkbook, selectedSheet),
          ImportUtils.getSheetByName(templateWorkbook, sheetName), selectedFileColumns,
          columnMatches, unlockedStyle);
    }
    fileWorkbook.close();
    templateInputStream.close();
    importService.writeWorkbook(template.getId(), templateWorkbook);
    return template;
  }

  @Override
  public void sendFileExcessRowsNotification(ImportTypeEnum type, InputStream fileInputStream,
      List<String> selectedSheets, AIUser currentUser) throws IOException, InvalidFormatException {
    boolean isExceeding = false;
    int maxRows = (int) ImportUtils.getImportInfo(type, ImportInfoEnum.MAX_ROWS);
    int headerRow = (int) ImportUtils.getImportInfo(type, ImportInfoEnum.TEMPLATE_HEADERS_ROW);
    Workbook fileWorkbook = WorkbookFactory.create(fileInputStream);
    for (String selectedSheet : selectedSheets) {
      Sheet sheet = ImportUtils.getSheetByName(fileWorkbook, selectedSheet);
      if (sheet.getLastRowNum() > maxRows + headerRow) {
        isExceeding = true;
      }
    }
    if (isExceeding) {
      importNotificationUtilService.sendFileExcessNotification(type, maxRows, currentUser);
    }
    fileWorkbook.close();
  }

  public DocumentDto getTemplateDocument(ImportTypeEnum importType, Long id) throws InterruptedException {
    DocumentDto template = importService.getDocument(id);
    return template == null ? this.createTemplate(importType) : template;
  }

  private DocumentDto createTemplate(ImportTypeEnum importType) throws InterruptedException {
    switch (importType) {
      case CONTACT -> {
        return contactExportService.exportContactTemplate();
      }
      case FUND -> {
        return fundExportService.exportFundTemplate();
      }
      case COMPANY -> {
        return companyExportService.exportCompanyTemplate();
      }
      case FUNDCASHFLOW -> {
        return cashFlowValuationExportService.exportFundCashFlowTemplate();
      }
      case VALUATION -> {
        return cashFlowValuationExportService.exportFundValuationTemplate();
      }
      case CAPITALCALL -> {
        return capitalCallAndDistExportService.exportCapitalCallAndDistTemplate();
      }
      case PORTFOLIO_LOAN -> {
        return loanExportService.exportLoanTemplate(ImportTypeEnum.PORTFOLIO_LOAN);
      }
      case INVESTOR_LOAN -> {
        return loanExportService.exportLoanTemplate(ImportTypeEnum.INVESTOR_LOAN);
      }
      case INVESTOR -> {
        return investorExportService.exportInvestorTemplate();
      }
      case DEAL -> {
        return dealExportService.exportDealTemplate();
      }
      case SHAREHOLDING -> {
        return shareholdingExportService.exportTemplate();
      }
//      case NOTICE -> {
//        return noticeTemplateExportService.exportNoticeTemplate();
//      }
      default -> {
        return null;
      }
    }
  }
}
