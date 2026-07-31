package com.africinvest.utils;

import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.*;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

public class ImportUtils {

  public static final int MAX_ROW_INDEX_500 = 500;
  public static final int MAX_ROW_INDEX_100 = 100;
  public static final int MERGED_REGION_SIZE_5 = 5;
  public static final int DEFAULT_IMPORT_VALUE = 100;

  private ImportUtils() {
  }

  public static String getCellValue(Cell cell) {
    if (cell == null) {
      return "";
    } else {
      CellType cellType = cell.getCellTypeEnum();
      if (cellType == CellType.STRING) {
        return cell.getStringCellValue().trim();
      } else if (cellType == CellType.NUMERIC) {
        int intValue = (int) cell.getNumericCellValue();
        return String.valueOf(intValue);
      } else {
        return "";
      }
    }
  }
  public static String getCellValue(Cell cell, FormulaEvaluator evaluator) {
    if (cell == null) {
      return "";
    } else {
      CellType cellType = cell.getCellTypeEnum();
      if (cellType == CellType.STRING) {
        return cell.getStringCellValue().trim();
      } else if (cellType == CellType.NUMERIC) {
        int intValue = (int) cell.getNumericCellValue();
        return String.valueOf(intValue);
      } else if ( cellType == CellType.FORMULA) {
        DataFormatter frFormatter = new DataFormatter(Locale.FRANCE);
        String value = frFormatter.formatCellValue(cell, evaluator);

        if ("#VALUE!".equals(value) || value.startsWith("#")) {
          DataFormatter usFormatter = new DataFormatter(Locale.US);
          value = usFormatter.formatCellValue(cell, evaluator);
        }

        return value;
      } else {
        return "";
      }
    }
  }

  public static Double getNumericValue(Cell cell) {
    if (cell == null) {
      return null;
    } else {
      CellType cellType = cell.getCellTypeEnum();
      if (cellType == CellType.NUMERIC) {
        return cell.getNumericCellValue();
      } else if (cellType == CellType.STRING) {
        try {
          return Double.parseDouble(cell.getStringCellValue().trim());
        } catch (NumberFormatException nfe) {
          return null;
        }
      } else {
        return null;
      }
    }
  }

  // get sheet from template
  public static Sheet getSheet(Workbook workbook, String sheetName) throws IOException {
    int index = workbook.getSheetIndex(sheetName);
    if (index == -1) {
      return null;
    }
    return workbook.getSheetAt(index);
  }

  public static void removeRowsAndShift(Sheet templateSheet, Workbook fileWorkbook,
      List<String> selectedSheets, List<String> selectedColumns, List<Integer> deletedRows,
      List<EnabledEntity> enabledEntities) {
    ImportUtils.removeRowsFromTemplate(templateSheet, deletedRows, enabledEntities);
    ImportUtils.removeRowsFromFile(fileWorkbook, selectedSheets, selectedColumns, deletedRows);
    ImportUtils.shift(templateSheet, fileWorkbook, enabledEntities, selectedSheets);
  }

  public static void removeRowsAndShiftWithMergedRegion(Sheet templateSheet, Workbook fileWorkbook,
      List<String> selectedSheets, List<String> selectedColumns, List<Integer> deletedRows,
      List<EnabledEntity> enabledEntities, int mergedRegionSize) {
    ImportUtils.removeRowsFromTemplateMergedRegion(templateSheet, deletedRows, enabledEntities,
        mergedRegionSize);
    ImportUtils.removeRowsFromFile(fileWorkbook, selectedSheets, selectedColumns, deletedRows);
    ImportUtils.shift(templateSheet, fileWorkbook, enabledEntities, selectedSheets);
  }

  //deleting row from template, file and enabled list after saving entity
  public static void removeRowsFromTemplate(Sheet sheet, List<Integer> rowNums,
      List<EnabledEntity> enabledEntities) {
    for (int rowNum : rowNums) {
      Row row = sheet.getRow(rowNum);
      if (row == null) {
        continue;
      }
      sheet.removeRow(row);
      removeEnabledEntity(rowNum, enabledEntities);
    }
  }

  public static void removeRowsFromTemplateMergedRegion(Sheet sheet, List<Integer> rowNums,
      List<EnabledEntity> enabledEntities, int mergedRegionSize) {
    for (int rowNum : rowNums) {
      Row mergedRow = sheet.getRow(rowNum);
      if (mergedRow == null) {
        continue;
      }
      for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
        CellRangeAddress range = sheet.getMergedRegion(i);
        if (range.getFirstRow() == rowNum) {
          sheet.removeMergedRegion(i);
        }
      }
      for (int i = 0; i < mergedRegionSize; i++) {
        Row row = sheet.getRow(rowNum + i);
        if (row == null) {
          continue;
        }
        sheet.removeRow(row);
      }
      removeEnabledEntity(rowNum, enabledEntities);
    }
  }

  public static void removeRowsFromFile(Workbook workbook, List<String> selectedSheets,
      List<String> selectedColumns, List<Integer> rowNums) {
    for (String sheetName : selectedSheets) {
      Sheet sheet = workbook.getSheet(sheetName);
      if (sheet == null || !isContainingColumns(sheet, selectedColumns)) {
        continue;
      }
      for (int rowNum : rowNums) {
        Row row = sheet.getRow(rowNum);
        if (row == null) {
          continue;
        }
        sheet.removeRow(row);
      }
    }
  }

  public static void shift(Sheet sheet, Workbook workbook, List<EnabledEntity> enabledEntities,
      List<String> selectedSheets) {
    shiftRows(sheet);
    shiftFileRows(workbook, selectedSheets);
    shiftEnabledEntities(enabledEntities);
  }

  public static boolean isContainingColumns(Sheet sheet, List<String> selectedColumns) {
    Row headerRow = sheet.getRow(0);
    if (headerRow != null) {
      for (int i = 0; i < headerRow.getLastCellNum(); i++) {
        Cell headerCell = headerRow.getCell(i);
        if (headerCell != null && selectedColumns.contains(headerCell.getStringCellValue())) {
          return true;
        }
      }
    }
    return false;
  }

  public static void shiftRows(Sheet sheet) {
    for (int i = 1; i < sheet.getLastRowNum(); i++) {
      Row currentRow = sheet.getRow(i);
      if (isRowEmpty(currentRow) && i < sheet.getLastRowNum()) {
        try {
          sheet.shiftRows(i + 1, sheet.getLastRowNum(), -1);
          i--;
        } catch (IllegalStateException e) {
          if (e.getMessage() != null && e.getMessage().contains("Cannot add merged region") &&
              e.getMessage().contains("because it overlaps with an existing merged region")) {
            System.err.println("Warning: Ignoring merged region conflict at row " + i + ": " + e.getMessage());
          } else {
            throw e;
          }
        }
      }
    }
  }

  public static void shiftFileRows(Workbook workbook, List<String> selectedSheets) {
    for (String sheetName : selectedSheets) {
      Sheet sheet = workbook.getSheet(sheetName);
      if (sheet != null) {
        shiftRows(sheet);
      }
    }
  }

  public static void shiftEnabledEntities(List<EnabledEntity> enabledEntities) {
    for (int i = 0; i < enabledEntities.size(); i++) {
      if (enabledEntities.get(i).getRow() == -1) {
        if (i < enabledEntities.size() - 1) {
          for (int j = i + 1; j < enabledEntities.size(); j++) {
            enabledEntities.set(j - 1, enabledEntities.get(j));
          }
          i--;
        }
        enabledEntities.remove(enabledEntities.size() - 1);
      }
    }
  }

  public static void removeEnabledEntity(int rowNum, List<EnabledEntity> enabledEntities) {
    for (EnabledEntity entity : enabledEntities) {
      if (entity.getRow() == rowNum) {
        enabledEntities.set(enabledEntities.indexOf(entity),
            new EnabledEntity(-1, entity.isEnabled()));
      }
    }
  }

  //check if empty
  public static boolean isSheetEmpty(Sheet sheet) {
    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
      if (!isRowEmpty(sheet.getRow(i))) {
        return false;
      }
    }
    return true;
  }

  public static boolean isRowEmpty(Row row) {
    if (row == null) {
      return true;
    } else {
      for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
        Cell cell = row.getCell(c);
        if (cell != null && cell.getCellTypeEnum() != CellType.BLANK && cell.getCellTypeEnum()!=CellType.FORMULA && !getCellValue(cell).trim()
            .isEmpty()) {
          return false;
        }
      }
    }
    return true;
  }

  public static boolean isRowPartEmpty(Row row, int start, int stop) {
    for (int i = start; i < stop; i++) {
      Cell cell = row.getCell(i);
      if (cell != null && cell.getCellTypeEnum() != CellType.BLANK && !ImportUtils.getCellValue(
          cell).trim().isEmpty()) {
        return false;
      }
    }
    return true;
  }

  //copying from original file to template
  public static void copyFileSheetContentToTemplateSheet(ImportTypeEnum importType, Sheet fileSheet,
      Sheet templateSheet, List<String> selectedFileColumns, Map<String, String> columnMatches,
      CellStyle unlockedStyle) {
    int templateHeaderRowNumber = (Integer) ImportUtils.getImportInfo(importType,
        ImportInfoEnum.TEMPLATE_HEADERS_ROW);
    int templateMaxRows = (Integer) ImportUtils.getImportInfo(importType, ImportInfoEnum.MAX_ROWS);
    int mergedRegionSize = (Integer) ImportUtils.getImportInfo(importType,
        ImportInfoEnum.MERGED_REGION_SIZE);
    Row fileHeader = fileSheet.getRow(0) != null ? fileSheet.getRow(0) : fileSheet.createRow(0);
    Row templateHeader = templateSheet.getRow(templateHeaderRowNumber);
    List<String> selectedColumnsInSheet = new ArrayList<>();
    getSelectedColumnsInSheet(fileHeader, selectedColumnsInSheet, selectedFileColumns);
    if (!selectedColumnsInSheet.isEmpty()) {
      insertIntoTemplateSheet(fileSheet, templateSheet, fileHeader, templateHeader,
          templateHeaderRowNumber, mergedRegionSize, templateMaxRows, selectedColumnsInSheet,
          columnMatches, unlockedStyle);
    }
  }

  public static void insertIntoTemplateSheet(Sheet fileSheet, Sheet templateSheet, Row fileHeader,
      Row templateHeader, int templateHeaderRowNumber, int mergedRegionSize, int templateMaxRows,
      List<String> selectedColumnsInSheet, Map<String, String> columnMatches,
      CellStyle unlockedStyle) {
    List<String> templateHeaders = getTemplateHeaders(templateHeader);
    for (int i = 0; i < fileHeader.getLastCellNum(); i++) {
      Cell fileCell = fileHeader.getCell(i);
      if (fileCell != null) {
        if (fileCell.getCellTypeEnum().equals(CellType.STRING) && selectedColumnsInSheet.contains(
            fileCell.getStringCellValue())) {
          for (int j = 0; j < templateHeader.getLastCellNum(); j++) {
            String rawTemplateCellValue = templateHeader.getCell(j).getStringCellValue();
            String templateCellValue = rawTemplateCellValue.replace(" (*)", "");
            if (columnMatches.containsKey(templateCellValue) && isMatching(
                fileCell.getStringCellValue(), templateCellValue, columnMatches)) {
              //This is for duplicate custom fields when matching give priority to required one
              if (rawTemplateCellValue.contains(" (*)") || !templateHeaders.contains(templateCellValue + " (*)")) {
                insertIntoTemplateCell(fileSheet, templateSheet, templateHeaderRowNumber,
                    mergedRegionSize, templateMaxRows, unlockedStyle, i, j);
                columnMatches.remove(templateCellValue);
              }
            }
          }
        }
      }
    }
  }

  private static List<String> getTemplateHeaders(Row templateHeader) {
    List<String> templateHeaders = new ArrayList<>();
    for (int j = 0; j < templateHeader.getLastCellNum(); j++) {
      String templateCellValue = templateHeader.getCell(j).getStringCellValue();
      templateHeaders.add(templateCellValue);
    }
    return templateHeaders;
  }

  private static boolean isMatching(String fileCellValue, String templateCellValue,
      Map<String, String> columnMatches) {
    return Objects.equals(columnMatches.get(templateCellValue), fileCellValue);
  }

  private static void insertIntoTemplateCell(Sheet fileSheet, Sheet templateSheet,
      int templateHeaderRowNumber, int mergedRegionSize, int templateMaxRows,
      CellStyle unlockedStyle, int i, int j) {
    DataFormatter formatter = createFormatter();
    DecimalFormat decimalFormat = new DecimalFormat("#.###############");
    boolean firstRow = true;
    for (int k = 1; k < templateMaxRows; k++) {
      if (!ImportUtils.isRowEmpty(fileSheet.getRow(k)) && fileSheet.getRow(k).getCell(i) != null) {
        int templateRow =
            firstRow ? k + templateHeaderRowNumber : k + templateHeaderRowNumber + mergedRegionSize;
        firstRow = false;
        Cell cell = fileSheet.getRow(k).getCell(i);
        if (templateSheet.getRow(templateRow) == null) {
          templateSheet.createRow(templateRow);
        }
        Cell newCell =
            templateSheet.getRow(templateRow).getCell(j) != null ? templateSheet.getRow(templateRow)
                .getCell(j) : templateSheet.getRow(templateRow).createCell(j);
        newCell.setCellStyle(unlockedStyle); // check styles for number and dates
        newCell.setCellValue(formatCellValue(cell, formatter, decimalFormat).trim());
        System.out.println(newCell);
      }
    }
  }

  private static String formatCellValue(Cell cell, DataFormatter formatter,
      DecimalFormat decimalFormat) {
    if (cell != null && cell.getCellTypeEnum() == CellType.NUMERIC
        && !DateUtil.isCellDateFormatted(cell)) {
      return decimalFormat.format(cell.getNumericCellValue());
    } else {
      return formatter.formatCellValue(cell);
    }
  }

  private static DataFormatter createFormatter() {
    DataFormatter formatter = new DataFormatter(Locale.FRENCH);
    formatter.addFormat("m/d/yy", new java.text.SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED));
    formatter.addFormat("d/m/yy", new java.text.SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED));
    formatter.addFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED,
        new java.text.SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED));
    return formatter;
  }


  public static String formatCellValue(Cell cell) {
    DataFormatter formatter = createFormatter();
    return formatter.formatCellValue(cell).trim();
  }

  public static String formatNumberCellValue(Cell cell) {
    double number = cell.getNumericCellValue();
    return "%,.2f".formatted(number).replace(",", " ")
        .replace(".", ",");
  }

  private static void getSelectedColumnsInSheet(Row fileHeader, List<String> selectedColumnsInSheet,
      List<String> selectedFileColumns) {
    for (int col = 0; col < fileHeader.getLastCellNum(); col++) {
      Cell cell = fileHeader.getCell(col);
      if (cell != null && cell.getCellTypeEnum().equals(CellType.STRING)
          && selectedFileColumns.contains(cell.getStringCellValue())) {
        selectedColumnsInSheet.add(cell.getStringCellValue());
      }
    }
  }

  public static Sheet getSheetByName(Workbook workbook, String sheetName) {
    int index = workbook.getSheetIndex(sheetName);
    return workbook.getSheetAt(index);
  }

  public static Workbook getWorkbook(InputStream fileInputStream) throws IOException, InvalidFormatException {
    Workbook workbook = WorkbookFactory.create(fileInputStream);
    fileInputStream.close();
    return workbook;
  }

  public static Object getImportInfo(ImportTypeEnum importType, ImportInfoEnum info) {
    switch (importType) {
      case CONTACT -> {
        return getContactImportInfo(info);
      }
      case COMPANY -> {
        return getCompanyImportInfo(info);
      }
      case FUND -> {
        return getFundImportInfo(info);
      }
      case FUNDCASHFLOW -> {
        return getFundCashflowImportInfo(info);
      }
      case VALUATION -> {
        return getValuationImportInfo(info);
      }
      case CAPITALCALL -> {
        return getCapTableImportInfo(info);
      }
      case PORTFOLIO_LOAN -> {
        return getPortfolioLoanImportInfo(info);
      }
      case INVESTOR_LOAN -> {
        return getInvestorLoanImportInfo(info);
      }
      case INVESTOR -> {
        return getInvestorImportInfo(info);
      }
      case DEAL -> {
        return getDealImportInfo(info);
      }
      case NOTICE -> {
        return getNoticeImportInfo(info);
      }
      case SHAREHOLDING -> {
        return getShareholdingImportInfo(info);
      }
      default -> {
        return null;
      }
    }
  }

  private static String getShareholdingImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import CapTables";
      }
      case TEMPLATE_NAME, SHEET_NAME -> {
        return "Events";
      }
      case TEMPLATE_TYPE -> {
        return "xlsx";
      }
      default -> {
        return null;
      }
    }
  }

  private static String getNoticeImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Notices";
      }
      case TEMPLATE_NAME, SHEET_NAME -> {
        return "Notice";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getDealImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Deals";
      }
      case TEMPLATE_NAME, SHEET_NAME -> {
        return "Deal Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_100;
      }
      case TEMPLATE_HEADERS_ROW -> {
        return 1;
      }
      case MERGED_REGION_SIZE -> {
        return 0;
      }
      case CUSTOM_FIELD_SCOPE -> {
        return Pair.of(CustomFormModulesEnum.DEAL, List.of("DEAL.DEAL_ITEMS.PROFILE", "DEAL.DEAL_ITEMS.EXIT"));
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getInvestorImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Investors";
      }
      case TEMPLATE_NAME -> {
        return "Investors Template";
      }
      case SHEET_NAME -> {
        return "Investors";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      case CUSTOM_FIELD_SCOPE -> {
        return Pair.of(CustomFormModulesEnum.INVESTOR, List.of("INVESTORS.PROFILE_ITEMS.MAIN"));
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getPortfolioLoanImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Loans";
      }
      case TEMPLATE_NAME -> {
        return "PortfolioLoans";
      }
      case SHEET_NAME -> {
        return "Loans";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW -> {
        return 1;
      }
      case MERGED_REGION_SIZE -> {
        return MERGED_REGION_SIZE_5;
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getInvestorLoanImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Loans";
      }
      case TEMPLATE_NAME -> {
        return "InvestorLoans";
      }
      case SHEET_NAME -> {
        return "Loans";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW -> {
        return 1;
      }
      case MERGED_REGION_SIZE -> {
        return MERGED_REGION_SIZE_5;
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getCapTableImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import CapitalCalls";
      }
      case TEMPLATE_NAME -> {
        return "CapitalCallAndDist";
      }
      case SHEET_NAME -> {
        return "CapitalCallAndDist Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getValuationImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Valuations";
      }
      case TEMPLATE_NAME -> {
        return "Valuations";
      }
      case SHEET_NAME -> {
        return "Valuations Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return DEFAULT_IMPORT_VALUE;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getFundCashflowImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import FundCashFlows";
      }
      case TEMPLATE_NAME -> {
        return "FundCashFlows";
      }
      case SHEET_NAME -> {
        return "FundCashFlows Template";
      }
      case TEMPLATE_TYPE -> {
        return "xlsx";
      }
      case MAX_ROWS -> {
        return 100;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getFundImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Funds";
      }
      case TEMPLATE_NAME -> {
        return "FundTemplate";
      }
      case SHEET_NAME -> {
        return "Fund Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      case CUSTOM_FIELD_SCOPE -> {
        return Pair.of(CustomFormModulesEnum.FUND, List.of("FUND.FUND_ITEMS.PROFILE"));
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getCompanyImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Companies";
      }
      case TEMPLATE_NAME, SHEET_NAME -> {
        return "Company Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW -> {
        return 1;
      }
      case MERGED_REGION_SIZE -> {
        return 0;
      }
      case CUSTOM_FIELD_SCOPE -> {
        return Pair.of(CustomFormModulesEnum.COMPANY, List.of("COMPANY.COMPANY_ITEMS.PROFILE"));
      }
      default -> {
        return null;
      }
    }
  }

  private static Object getContactImportInfo(ImportInfoEnum info) {
    switch (info) {
      case IMPORT_NAME -> {
        return "Import Contacts";
      }
      case TEMPLATE_NAME, SHEET_NAME -> {
        return "Contacts Template";
      }
      case TEMPLATE_TYPE -> {
        return "xls";
      }
      case MAX_ROWS -> {
        return MAX_ROW_INDEX_500;
      }
      case TEMPLATE_HEADERS_ROW, MERGED_REGION_SIZE -> {
        return 0;
      }
      case CUSTOM_FIELD_SCOPE -> {
        return Pair.of(CustomFormModulesEnum.CONTACT, Arrays.asList("CONTACTS.NEW_PROFILE", "CONTACTS.CONTACTS_ITEMS.KYC"));
      }
      default -> {
        return null;
      }
    }
  }

  public static String insertUnderscoreIfNeeded(String originalString) {
    if (!originalString.isEmpty() && !Character.isLetter(originalString.charAt(0))) {
      return "_" + originalString;
    } else {
      return originalString;
    }
  }
}
