package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.CustomFieldDto;
import com.africinvest.erp.dto.importExcel.CellTypeEnum;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.formBuilder.FormBuilderService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.ImportUtils;
import com.africinvest.utils.TemplateExportHeaderUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemplateGenerationServiceImpl {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IDataValidationService dataValidationService;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final FormBuilderService formBuilderService;
  private final CustomFieldMapper customFieldMapper;
  private final IDocumentService documentService;
  private final SessionBean sessionBean;
  // remove specialCharacters from indirect cell reference due rangeName not accepting special characters + " "
  private final List<String> specialCharacters = Arrays.asList(
      "&", "-", "/", "*", ".", ",", "à", "â", "ä", "è", "é", "ê", "ç", "á"
  );

  private static final int THIRTY = 30;
  private static final int TWO_HUNDRED_FIFTY_SIX = 256;

  @Value("${application.temporaryFileImport}")
  private String exportPath;

  public DocumentDto exportTemplate(String templateName, String type, Workbook workbook) {
    String extension = "." + type;
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + extension;
    String fullTemplateName = templateName + extension;
    workbook.setSheetHidden(0, true);
    workbook.setActiveSheet(workbook.getNumberOfSheets() > 1 ? 1 : 0);
    DocumentDto documentDto = null;
    try {
      Document document = documentService.createDocument(fullTemplateName, uniqueName + extension, fullTemplateName, filePath,
          null, workbook, sessionBean.getUser(), true, true);
      document.setMimeType(this.getWorkbookMimeType(type));
      Document savedDocument = documentRepository.save(document);
      documentDto = documentMapper.documentToDocumentDto(savedDocument);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  public Workbook createWorkbook(String type) {
    return switch (type) {
      case ("xls") -> new HSSFWorkbook();
      case ("xlsx") -> new XSSFWorkbook();
      default -> null;
    };
  }

  public String getWorkbookMimeType(String type) {
    return switch (type) {
      case ("xls") -> "application/vnd.ms-excel";
      case ("xlsx") -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\n";
      default -> null;
    };
  }

  public Sheet createTemplateSheet(Workbook workbook, String sheetName) {
    Sheet sheet = workbook.createSheet(sheetName);
    sheet.setSelected(true);
//        sheet.protectSheet("");
    return sheet;
  }

  public Sheet createParamSheet(Workbook workbook, String sheetName) {
    Sheet sheet = workbook.createSheet(sheetName);
    sheet.setSelected(false);
    sheet.protectSheet("");
    return sheet;
  }

  public void addParameters(Workbook workbook, Sheet sheet, Map<String, List<String>> params) {
    int colNumber = 0;
    this.createEmptyListNamedRange(workbook, sheet);
    for (Map.Entry<String, List<String>> entry : params.entrySet()) {
      this.addParameter(workbook, sheet, colNumber, entry);
      colNumber++;
    }
  }

  public void addParameter(Workbook workbook, Sheet sheet, int colNumber,
      Map.Entry<String, List<String>> parameter) {
    String key = parameter.getKey();
//    List<String> items = parameter.getValue().stream().sorted().collect(Collectors.toList());
    List<String> items = new ArrayList<>(parameter.getValue());
    items.removeAll(Arrays.asList("", "#"));
    this.createParameterHeader(sheet, colNumber, key);
    int rowNumber = 1;
    for (String item : items) {
      Row row = this.getRow(sheet, rowNumber);
      rowNumber++;
      row.createCell(colNumber).setCellValue(item);
    }
    String colLetter = CellReference.convertNumToColString(colNumber);
    Name namedRange = workbook.createName();
    namedRange.setNameName(ImportUtils.insertUnderscoreIfNeeded(key));
    String reference;
    if (items.isEmpty()) {
      reference = "EmptyList";
      //reference = sheet.getSheetName() + "!$" + colLetter + "$2:$" + colLetter + "$" + rowNumber;
    } else {
      reference = sheet.getSheetName() + "!$" + colLetter + "$2:$" + colLetter + "$" + rowNumber;
    }
    namedRange.setRefersToFormula(reference);
  }

  private void createEmptyListNamedRange(Workbook workbook, Sheet sheet) {
    //Apache poi Excel automatically interprets an empty cell as 0 when used in data validation so I'm forcing a Null cel to get #Ref
    String emptyRange = sheet.getSheetName() + "!$Z$100:$Z$100";
    Name emptyListName = workbook.createName();
    emptyListName.setNameName("EmptyList");
    emptyListName.setRefersToFormula(emptyRange);
  }

  public Row getRow(Sheet sheet, int rowNumber) {
    Row row = sheet.getRow(rowNumber);
    if (row == null) {
      row = sheet.createRow(rowNumber);
    }
    return row;
  }

  private void createParameterHeader(Sheet sheet, int colNumber, String key) {
    if (sheet.getRow(0) == null) {
      sheet.createRow(0).createCell(colNumber).setCellValue(key);
    } else {
      sheet.getRow(0).createCell(colNumber).setCellValue(key);
    }
  }

  public void createTemplateHeader(Sheet sheet, int rowNumber, List<TemplateHeader> templateHeaders, CellStyle style, int width) {
    Row headersRow = sheet.createRow(rowNumber);
    for (int i = 0; i < templateHeaders.size(); i++) {
      TemplateHeader templateHeader = templateHeaders.get(i);
      Cell headerCell = headersRow.createCell(i);
      String header = templateHeader.getName();
      if (templateHeader.isRequired()) {
        headerCell.setCellValue(header + " (*)");
      } else {
        headerCell.setCellValue(header);
      }
      headerCell.setCellStyle(style);
      sheet.setColumnWidth(i, width);
    }
  }

  public void setColumnsWidth(Sheet sheet, int width) {
    for (int i = 0; i < TWO_HUNDRED_FIFTY_SIX; i++) {
      sheet.setColumnWidth(i, width);
    }
  }

  public void setDateCellStyle(Sheet sheet, CellStyle cellStyle, List<String> headers,
      String colHeader, int rowNumber) {
    sheet.getRow(rowNumber).getCell(headers.indexOf(colHeader)).setCellStyle(cellStyle);
  }
  public void setDateCellStyleForAllRows(
          Sheet sheet,
          CellStyle cellStyle,
          List<String> headers,
          String colHeader,
          int firstRow,
          int lastRow) {

    int column = headers.indexOf(colHeader);

    for (int row = firstRow; row <= lastRow; row++) {
      Row r = sheet.getRow(row);
      if (r == null) {
        r = sheet.createRow(row);
      }

      Cell cell = r.getCell(column);
      if (cell == null) {
        cell = r.createCell(column);
      }

      cell.setCellStyle(cellStyle);
    }
  }

  public void setNumericCell(Sheet sheet, DataValidationHelper dvHelper, List<String> headers,
      String colHeader, int firstRow,int lastRow) {
    int cellNumber = headers.indexOf(colHeader);
    this.setNumericCell(sheet, dvHelper,  firstRow, lastRow, cellNumber);
  }

  public void setNegNumericCell(Sheet sheet, DataValidationHelper dvHelper, List<String> headers,
      String colHeader,int firstRow,int lastRow) {
    int cellNumber = headers.indexOf(colHeader);
    this.setNegativeNumericCell(sheet, dvHelper, firstRow, lastRow, cellNumber);
  }

  public void setNumericCell(Sheet sheet, DataValidationHelper dvHelper,  int firstRow,int lastRow,
      int cellNumber) {
    DataValidationConstraint dvConstraint = dvHelper.createNumericConstraint(
        DataValidationConstraint.ValidationType.DECIMAL,
        DataValidationConstraint.OperatorType.BETWEEN, String.valueOf(0.00f),
        String.valueOf(Float.MAX_VALUE));
    CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, cellNumber,
        cellNumber);
    DataValidation validation = dvHelper.createValidation(dvConstraint, addressList);
    validation.setSuppressDropDownArrow(false);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide numeric value.");
    sheet.addValidationData(validation);
  }

  public void setNegativeNumericCell(Sheet sheet, DataValidationHelper dvHelper,  int firstRow,int lastRow,
      int cellNumber) {
    DataValidationConstraint dvConstraint = dvHelper.createNumericConstraint(
        DataValidationConstraint.ValidationType.DECIMAL,
        DataValidationConstraint.OperatorType.BETWEEN, String.valueOf(-Float.MAX_VALUE),
        String.valueOf(Float.MAX_VALUE));
    CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, cellNumber,
        cellNumber);
    DataValidation validation = dvHelper.createValidation(dvConstraint, addressList);
    validation.setSuppressDropDownArrow(false);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide numeric value.");
    sheet.addValidationData(validation);
  }

  public void setAddressList(Sheet sheet, DataValidationHelper dvHelper, List<String> headers,
      String colHeader, String constraintName,  int firstRow,int lastRow) {
    long count = colHeader.chars().filter(ch -> ch == '~').count();
    int cellNumber = this.findNthOccurrenceIndex(headers, colHeader, count);
    this.setAddressList(sheet, dvHelper, constraintName, firstRow,lastRow, cellNumber);
  }

  int findNthOccurrenceIndex(List<String> headers, String colHeader, long count) {
    colHeader = colHeader.replace("~", "");
    if (count == 0) {
      count++;
    }
    int occurrenceCount = 0;
    for (int i = 0; i < headers.size(); i++) {
      if (colHeader.equals(headers.get(i))) {
        occurrenceCount++;
        if (occurrenceCount == count) {
          return i;
        }
      }
    }
    return -1;
  }

  public void setAddressList(Sheet sheet, DataValidationHelper dvHelper, String constraintName,
                             int firstRow,int lastRow, int cellNumber) {
    DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint(constraintName);
    CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, cellNumber,
        cellNumber);
    DataValidation validation = dvHelper.createValidation(dvConstraint, addressList);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    sheet.addValidationData(validation);
  }

  public String generateIndirectFormula(List<String> headers, List<String> sourceHeaders, int rowNumber ,String targetSuffix) {
    List<String> parts = new ArrayList<>();

    for (String header : sourceHeaders) {
      String cellRef = "$" + CellReference.convertNumToColString(headers.indexOf(header))
              + "$" + (rowNumber + 1);

      String substitute = "SUBSTITUTE(" + cellRef + ",\" \",\"\")";

      for (String s : this.specialCharacters) {
        substitute = "SUBSTITUTE(" + substitute + ",\"" + s + "\",\"\")";
      }

      parts.add(substitute);
    }

    // concaténer avec "_"
    String joined = String.join(" & \"_\" & ", parts);

    if (targetSuffix != null && !targetSuffix.isEmpty()) {
      return "INDIRECT(" + joined + " & \"" + targetSuffix + "\")";
    } else {
      return "INDIRECT(" + joined + ")";
    }
  }

  public void setConditionalFormatting(
          SheetConditionalFormatting sheetCF,
          List<String> headers,
          List<String> conditionsList,
          String fieldName,
          String refName,
          int maxRows) {

    int fieldIndex = headers.indexOf(fieldName);
    int refIndex = headers.indexOf(refName);
    CellRangeAddress[] region = {
            new CellRangeAddress(1, maxRows - 1, fieldIndex, fieldIndex)
    };
    String cellReference = "$" + CellReference.convertNumToColString(refIndex) + "2";

    for (int start = 0; start < conditionsList.size(); start += THIRTY) {

      int end = Math.min(start + THIRTY, conditionsList.size());
      List<String> subList = conditionsList.subList(start, end);

      String formula = getConditionalFormattingRule(cellReference, subList);

      if (!formula.isEmpty()) {

        ConditionalFormattingRule rule =
                sheetCF.createConditionalFormattingRule(formula);

        PatternFormatting pattern = rule.createPatternFormatting();
        pattern.setFillBackgroundColor(IndexedColors.GREY_50_PERCENT.index);

        sheetCF.addConditionalFormatting(region, rule);
      }
    }
  }

  public String getConditionalFormattingRule(String cellReference, List<String> transNaturesList) {
    StringBuilder sb = new StringBuilder();
    transNaturesList.forEach(
        elem -> sb.append("(").append(cellReference).append(" = ").append("\"").append(elem)
            .append("\"),"));
    return sb.isEmpty() ? "" : "OR(" + sb.substring(0, sb.length() - 1) + ")";
  }

  public CellStyle createCenterCellStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setLocked(true);
    style.setAlignment(HorizontalAlignment.CENTER);
    return style;
  }

  public CellStyle createDateCellStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    String excelFormatPattern = DateFormatConverter.convert(Locale.FRANCE, DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    style.setDataFormat(workbook.createDataFormat().getFormat(excelFormatPattern));
    style.setLocked(false);
    return style;
  }

  public CellStyle createSepBorderNumericStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setLocked(false);
    return style;
  }

  public CellStyle createUnlockedCellStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setLocked(false);
    return style;
  }

  public CellStyle createMergedGrayStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillForegroundColor(HSSFColor.HSSFColorPredefined.GREY_25_PERCENT.getIndex());
    return style;
  }

  public CellStyle createMergedGrayStyleWithBorder(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setFillForegroundColor(HSSFColor.HSSFColorPredefined.GREY_25_PERCENT.getIndex());
    return style;
  }

  public CellStyle createBorderCellStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    return style;
  }

  public CellStyle createCenterStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    return style;
  }

  public CellStyle createCenterBorderCellStyle(Workbook workbook) {
    CellStyle style = workbook.createCellStyle();
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setAlignment(HorizontalAlignment.CENTER);
    return style;
  }

  public void addBorderMergedRegion(Sheet sheet, int firstRow, int lastRow, int firstCol,
      int lastCol) {
    CellRangeAddress cellRangeAddress = new CellRangeAddress(firstRow, lastRow, firstCol, lastCol);
    sheet.addMergedRegion(cellRangeAddress);
    RegionUtil.setBorderTop(BorderStyle.THIN, cellRangeAddress, sheet);
    RegionUtil.setBorderBottom(BorderStyle.THIN, cellRangeAddress, sheet);
    RegionUtil.setBorderLeft(BorderStyle.THIN, cellRangeAddress, sheet);
    RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress, sheet);
  }

  public void unlockCells(Sheet sheet, int rowNumber, int colNumber, CellStyle style) {
    Row row = this.getRow(sheet, rowNumber);
    for (int i = 0; i <= colNumber - 1; i++) {
      row.createCell(i).setCellStyle(style);
    }
  }
  public void unlockCellsForAllRows(
          Sheet sheet,
          int firstRow,
          int lastRow,
          int colNumber,
          CellStyle style) {

    for (int rowNum = firstRow; rowNum <= lastRow; rowNum++) {

      Row row = sheet.getRow(rowNum);
      if (row == null) {
        row = sheet.createRow(rowNum);
      }

      for (int i = 0; i <= colNumber - 1; i++) {
        Cell cell = row.getCell(i);
        if (cell == null) {
          cell = row.createCell(i);
        }
        cell.setCellStyle(style);
      }
    }
  }

  public void formatRow(Sheet sheet, int i, ImportTypeEnum importType, String client,
      DataValidationHelper dvHelper, List<TemplateHeader> templateHeaders, CellStyle unlockedCell,
      CellStyle dateCellStyle) {
    List<String> headers = TemplateExportHeaderUtils.getHeaders(templateHeaders);
    List<String> numericHeaders = TemplateExportHeaderUtils.getNumericCellsHeaders(templateHeaders);
    List<String> negativeNumericHeaders = TemplateExportHeaderUtils.getNegativeNumericCellsHeaders(
        templateHeaders);
    List<String> dateHeaders = TemplateExportHeaderUtils.getDateCellsHeaders(templateHeaders);
    this.unlockCells(sheet, i, headers.size(), unlockedCell);
    for (String numericHeader : numericHeaders) {
      this.setNumericCell(sheet, dvHelper, headers, numericHeader, i,i);
    }
    for (String negativeHeader : negativeNumericHeaders) {
      this.setNegNumericCell(sheet, dvHelper, headers, negativeHeader, i,i);
    }
    for (String dateHeader : dateHeaders) {
      this.setDateCellStyle(sheet, dateCellStyle, headers, dateHeader, i);
    }
    Map<String, String> dropdownHeadersWithAddressList = dataValidationService.getDropdownHeadersWithAddressList(importType, client);
    for (Map.Entry<String, String> entry : dropdownHeadersWithAddressList.entrySet()) {
      this.setAddressList(sheet, dvHelper, headers, entry.getKey(),
          entry.getValue(), i,i);
    }
    Map<String, List<String>> dropdownHeadersWithIndirectAddressList = dataValidationService.getDropdownHeadersWithIndirectAddressList(importType,
        client);
    Map<String, String> targetSuffixMap = dataValidationService.getTargetSuffixMap(importType);
    for (Map.Entry<String, List<String>> entry : dropdownHeadersWithIndirectAddressList.entrySet()) {
        this.setAddressList(sheet, dvHelper, headers, entry.getKey(),
                this.generateIndirectFormula(headers, entry.getValue(), i, targetSuffixMap.getOrDefault(entry.getKey(), null)), i,i);

    }
  }
  public void formatAllRows(Sheet sheet, int firstRow,int lastRow, ImportTypeEnum importType, String client,
                        DataValidationHelper dvHelper, List<TemplateHeader> templateHeaders, CellStyle unlockedCell,
                        CellStyle dateCellStyle) {
    List<String> headers = TemplateExportHeaderUtils.getHeaders(templateHeaders);
    List<String> numericHeaders = TemplateExportHeaderUtils.getNumericCellsHeaders(templateHeaders);
    List<String> negativeNumericHeaders = TemplateExportHeaderUtils.getNegativeNumericCellsHeaders(
            templateHeaders);
    List<String> dateHeaders = TemplateExportHeaderUtils.getDateCellsHeaders(templateHeaders);
    this.unlockCellsForAllRows(sheet, firstRow, lastRow, headers.size(), unlockedCell);
    for (String numericHeader : numericHeaders) {
      this.setNumericCell(sheet, dvHelper, headers, numericHeader,firstRow, lastRow);
    }
    for (String negativeHeader : negativeNumericHeaders) {
      this.setNegNumericCell(sheet, dvHelper, headers, negativeHeader,firstRow, lastRow);
    }
    for (String dateHeader : dateHeaders) {
      this.setDateCellStyleForAllRows(sheet, dateCellStyle, headers, dateHeader,firstRow, lastRow);
    }
    Map<String, String> dropdownHeadersWithAddressList = dataValidationService.getDropdownHeadersWithAddressList(importType, client);
    for (Map.Entry<String, String> entry : dropdownHeadersWithAddressList.entrySet()) {
      this.setAddressList(sheet, dvHelper, headers, entry.getKey(),
              entry.getValue(), firstRow,lastRow);
    }
    Map<String, List<String>> dropdownHeadersWithIndirectAddressList = dataValidationService.getDropdownHeadersWithIndirectAddressList(importType,
            client);
    Map<String, String> targetSuffixMap = dataValidationService.getTargetSuffixMap(importType);
    for (int row = firstRow; row <= lastRow; row++)
    {
      for (Map.Entry<String, List<String>> entry : dropdownHeadersWithIndirectAddressList.entrySet()) {
        this.setAddressList(sheet, dvHelper, headers, entry.getKey(),
                this.generateIndirectFormula(headers, entry.getValue(), row, targetSuffixMap.getOrDefault(entry.getKey(), null)), row,row);

      }
    }

  }

  public List<CustomFieldDto> getCustomFieldsByImportType(ImportTypeEnum importTypeEnum) {
    Object importInfo = ImportUtils.getImportInfo(importTypeEnum, ImportInfoEnum.CUSTOM_FIELD_SCOPE);

    if (importInfo instanceof Pair<?, ?> pair) {
      Object key = pair.getKey();
      Object value = pair.getValue();

      if (key instanceof CustomFormModulesEnum enum1 && value instanceof List<?> valueList) {

        if (valueList.stream().allMatch(item -> item instanceof String)) {
          List<String> stringList = valueList.stream()
              .map(item -> (String) item)
              .collect(Collectors.toCollection(ArrayList::new));

          Pair<CustomFormModulesEnum, List<String>> sectionDetails =
              Pair.of(enum1, stringList);

          return formBuilderService.getCustomFieldsByParentModuleAndSectionNameList(
              sectionDetails.getKey(), sectionDetails.getValue()
          );
        }
      }
    }

    return new ArrayList<>();
  }


  public List<CustomField> customFieldDtosToCustomFields(List<CustomFieldDto> customFieldDtos) {
    return customFieldMapper.customFieldDtosToCustomFields(customFieldDtos);
  }

  public List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameList(CustomFormModulesEnum customFormModule,
      List<String> sectionNameList) {
    return formBuilderService.getCustomFieldsByParentModuleAndSectionNameList(
        customFormModule, sectionNameList
    );
  }

  public List<TemplateHeader> getCustomFieldsHeadersByType(ImportTypeEnum importTypeEnum) {
    List<TemplateHeader> headers = new ArrayList<>();
    List<CustomFieldDto> customFields = this.getCustomFieldsByImportType(importTypeEnum);
    for (CustomFieldDto customFieldDto : customFields) {
      TemplateHeader templateHeader = this.getTemplateHeaderFromCustomFieldDto(customFieldDto);
      if (templateHeader != null) {
        headers.add(templateHeader);
      }
    }
    return headers;
  }

  public List<TemplateHeader> getCustomFieldsHeadersByCustomFormModuleAndSectionAndTabView(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName) {
    List<TemplateHeader> headers = new ArrayList<>();
    List<CustomFieldDto> customFields = formBuilderService.getCustomFieldsByParentModuleAndSectionNameAndTabViewName(customFormModule,
        customSectionName, customTabViewName);
    for (CustomFieldDto customFieldDto : customFields) {
      TemplateHeader templateHeader = this.getTemplateHeaderFromCustomFieldDto(customFieldDto);
      if (templateHeader != null) {
        headers.add(templateHeader);
      }
    }
    return headers;
  }

  public List<CustomFieldDto> getCustomFieldsByParentModuleAndSectionNameAndTabViewName(CustomFormModulesEnum customFormModule,
      String customSectionName, String customTabViewName) {
    return formBuilderService.getCustomFieldsByParentModuleAndSectionNameAndTabViewName(customFormModule, customSectionName,
        customTabViewName);
  }

  public List<TemplateHeader> getDealOverviewCustomFieldsHeaders() {
    List<TemplateHeader> headers = new ArrayList<>();
    List<CustomFieldDto> customFields = formBuilderService.getCustomFieldsByDealProfileTabAndDynamicTabs();
    for (CustomFieldDto customFieldDto : customFields) {
      TemplateHeader templateHeader = this.getTemplateHeaderFromCustomFieldDto(customFieldDto);
      if (templateHeader != null) {
        headers.add(templateHeader);
      }
    }
    return headers;
  }

  public List<CustomFieldDto> getCustomFieldsByDealProfileTabAndDynamicTabs() {
    return formBuilderService.getCustomFieldsByDealProfileTabAndDynamicTabs();
  }

  private TemplateHeader getTemplateHeaderFromCustomFieldDto(CustomFieldDto customField) {
    CellTypeEnum cellTypeEnum = this.getCellTypeEnumFromFieldType(customField.getFieldType());
    if (cellTypeEnum != null) {
      return new TemplateHeader(customField.getFieldName(), customField.isRequired(), cellTypeEnum);
    }
    return null;
  }

  private CellTypeEnum getCellTypeEnumFromFieldType(CustomFieldTypeEnum fieldTypeEnum) {
    return switch (fieldTypeEnum) {
      case text, email, textarea, dropdown, search, multi_text, multi_select, radio, checkbox, phone -> CellTypeEnum.STRING;
      case number -> CellTypeEnum.NUMBER;
      case date -> CellTypeEnum.DATE;
      case file, data_table -> null;
      default -> null;
    };
  }
}
