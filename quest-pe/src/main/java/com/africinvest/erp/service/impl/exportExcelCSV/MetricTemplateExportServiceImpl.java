package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewInformationDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricValueService;
import com.africinvest.erp.service.exportExcelCSV.IMetricTemplateExportService;
import com.africinvest.erp.service.exportExcelCSV.IMetricTemplateExportUtilsService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.hssf.util.HSSFColor.DARK_TEAL;
import org.apache.poi.hssf.util.HSSFColor.LIGHT_YELLOW;
import org.apache.poi.hssf.util.HSSFColor.WHITE;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.DataValidationConstraint.OperatorType;
import org.apache.poi.ss.usermodel.DataValidationConstraint.ValidationType;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.*;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricTemplateExportServiceImpl implements IMetricTemplateExportService {

  private static final int MIN_COLS = 30;
  private static final List<String> YES_NO_OPTIONS = new ArrayList<String>() {
    {
      add("yes");
      add("no");
    }
  };
  private static final List<String> GLOBAL_HEADERS = new ArrayList<String>() {
    {
      add("Company");
      add("Date/Period");
      add("Scenario");
      add("Period Value");
      add("Year Type");
      add("Period Type");
      add("M/Q/HY/Annual");
      add("Year");
    }
  };
  private static final List<String> NO_CONSTRAINT_GLOBAL_HEADERS = new ArrayList<String>() {
    {
      add("Period Value");
      add("M/Q/HY/Annual");
      add("Year");
    }
  };
  public static final int DATA_ROW_NUM = 2;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final IDealMetricsService metricsService;
  private final IMetricValueService metricValueService;
  private final IMetricTemplateExportUtilsService metricTemplateExportUtilsService;
  private final IMetricUtilsService metricUtilsService;
  @Value("${application.temporaryFileImport}")
  private String exportPath;


  public DocumentDto constructExcelTemplate(Map<String, List<MetricValueDto>> metrics)
      throws IOException {

    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet("Metrics");
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    XSSFRow row1 = sheet.createRow(0);
    XSSFCell titleHeeaderCell = row1.createCell(0);
    CellStyle sheetTitleStyle = createStyle(wb, LIGHT_YELLOW.index);
    titleHeeaderCell.setCellValue("Metrics");
    titleHeeaderCell.setCellStyle(sheetTitleStyle);
    XSSFCell currencyCell = row1.createCell(1);
    currencyCell.setCellValue("Used Currency : Local Currency");
    currencyCell.setCellStyle(sheetTitleStyle);
    XSSFCell formulaIndicatorCell = row1.createCell(2);
    formulaIndicatorCell.setCellValue("Formula Cell should not be edited!");
    CellStyle sheetFormulaIndicatorStyle = createStyle(wb, HSSFColor.GREY_25_PERCENT.index);
    formulaIndicatorCell.setCellStyle(sheetFormulaIndicatorStyle);

    XSSFRow row2 = sheet.createRow(1);
    XSSFCell dateCell = row2.createCell(0);
    dateCell.setCellValue("Date : " + format.format(new Date()));
    dateCell.setCellStyle(sheetTitleStyle);
    creatSheet(metrics, wb, sheet);
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("Metrics.xlsx", uniqueName + ".xlsx", filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(document));

  }

  private void creatSheet(Map<String, List<MetricValueDto>> metrics, XSSFWorkbook wb,
      XSSFSheet sheet) {
    String headerStyleRGBCode = "7ebedf";
    CellStyle numberStyle = wb.createCellStyle();
    numberStyle.setAlignment(HorizontalAlignment.CENTER);
    Font font = wb.createFont();
    font.setBold(true);
    numberStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    CellStyle blueHeaderStyle = createStyleFromRGBCode(wb, "dfecf1".toCharArray());
    Font font2 = wb.createFont();
    font2.setFontHeightInPoints((short) 10);
    blueHeaderStyle.setFont(font2);
    CellStyle templateHeaderStyle = createStyleFromRGBCode(wb, headerStyleRGBCode.toCharArray());
    templateHeaderStyle.setFont(font2);
    CellStyle groupHeaderStyle = createStyleFromRGBCode(wb, "dfecf1".toCharArray());
    CellStyle groupHeaderWhiteStyle = createStyleFromRGBCode(wb, "ffffff".toCharArray());
    CellStyle sheetTitleStyle = createStyle(wb, LIGHT_YELLOW.index);
    /* sheet title */

    XSSFRow headersRow = sheet.createRow(6);

    List<String> headers = new ArrayList<>();

    headers.add("Periods");
    headers.addAll(metrics.keySet());
    headersRow.createCell(0).setCellValue("Periods");
    setStyle(headersRow, sheetTitleStyle, headers.size() + 10);

    List<List<MetricValueDto>> metricsValues = new ArrayList<>();
    metricsValues.addAll(metrics.values());
    Map<String, List<String>> labelTemplateList = findAllMetricsLabel(metricsValues);
    List<String> labelMetricList = new ArrayList<>();

    for (Entry<String, List<String>> entry : labelTemplateList.entrySet()) {
      labelMetricList.add(entry.getKey());
    }
    List<MetricValueDto> metricsValueFromTheLastInstance = findAllMetricsLabelFromLastInstance(
        metricsValues);
    int k = 7;
    int counter = 0;
    String lastTemplate = "";
    String lastGroup = "";
    String fakeGroupName = "";

    Map<String, List<Integer>> labelGroupsToRowIndex = createAllSheetRows(sheet, labelTemplateList, k, lastTemplate,
        lastGroup, fakeGroupName, templateHeaderStyle, headers, labelMetricList, counter, metricsValueFromTheLastInstance, numberStyle, wb);

    boolean doStyle = true;
    for (Entry<String, List<Integer>> entry : labelGroupsToRowIndex.entrySet()) {
      String labelGroup = entry.getKey().substring(entry.getKey().indexOf("#key#") + 5);
      sheet.getRow(entry.getValue().get(0)).createCell(0).setCellValue(labelGroup);
      if (doStyle) {
        sheet.getRow(entry.getValue().get(0)).getCell(0).setCellStyle(groupHeaderStyle);
      } else {
        sheet.getRow(entry.getValue().get(0)).getCell(0).setCellStyle(groupHeaderWhiteStyle);
      }
      doStyle = !doStyle;
      if (entry.getValue().get(entry.getValue().size() - 1) - entry.getValue().get(0) > 1) {
        sheet.addMergedRegion(new CellRangeAddress(entry.getValue().get(0),
            entry.getValue().get(entry.getValue().size() - 1), 0, 0));
      }
    }
    sheet.autoSizeColumn(0);
    sheet.autoSizeColumn(1);
    sheet.autoSizeColumn(2);
  }

  public Map<String, List<Integer>> createAllSheetRows(XSSFSheet sheet, Map<String, List<String>> labelTemplateList, int k,
      String lastTemplate, String lastGroup, String fakeGroupName, CellStyle templateHeaderStyle, List<String> headers,
      List<String> labelMetricList, int counter, List<MetricValueDto> metricsValueFromTheLastInstance, CellStyle numberStyle,
      XSSFWorkbook wb) {
    Map<String, List<Integer>> labelGroupsToRowIndex = new LinkedHashMap<>();
    for (Entry<String, List<String>> entry : labelTemplateList.entrySet()) {
      if (k == 7) {
        lastTemplate = entry.getValue().get(0);
        lastGroup = entry.getValue().get(1);
        fakeGroupName = lastTemplate + "#key#" + lastGroup;
        k = addCellToTemplate(sheet, k, lastTemplate, templateHeaderStyle, headers, labelGroupsToRowIndex, fakeGroupName);
      }
      if (k != 9) {
        if (!entry.getValue().get(0).equals(lastTemplate)) {
          lastTemplate = entry.getValue().get(0);
          lastGroup = entry.getValue().get(1);
          fakeGroupName = lastTemplate + "#key#" + lastGroup;
          k = addCellToTemplate(sheet, k, lastTemplate, templateHeaderStyle, headers, labelGroupsToRowIndex, fakeGroupName);
        } else if (!entry.getValue().get(1).equals(lastGroup)) {
          lastGroup = entry.getValue().get(1);
          fakeGroupName = lastTemplate + "#key#" + lastGroup;
          labelGroupsToRowIndex.put(fakeGroupName, new ArrayList<Integer>());
          labelGroupsToRowIndex.get(fakeGroupName).add(k);
        }
      }

      XSSFRow row = sheet.getRow(k);
      if (sheet.getRow(k) == null) {
        row = sheet.createRow(k);
      }
      labelGroupsToRowIndex.get(fakeGroupName).add(k);
      XSSFCell labelCell = row.createCell(1);
      String label = labelMetricList.get(counter);
      if (labelMetricList.get(counter).indexOf("(#") > 0) {
        label = labelMetricList.get(counter)
            .substring(0, labelMetricList.get(counter).indexOf("(#"));
      }
      labelCell.setCellValue(label);
      addValidation(sheet, metricsValueFromTheLastInstance, counter, k, headers, row, numberStyle);
      addFormulaCellsIndicationStyle(counter, metricsValueFromTheLastInstance, wb, row);
      k++;
      counter++;
    }
    return labelGroupsToRowIndex;
  }

  public void addFormulaCellsIndicationStyle(int counter, List<MetricValueDto> metricsValueFromTheLastInstance, XSSFWorkbook wb,
      XSSFRow row) {
    if (metricsValueFromTheLastInstance.get(counter).isHasFormula()) {
      CellStyle greyFormulaStyle = wb.createCellStyle();
      greyFormulaStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
      greyFormulaStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
      greyFormulaStyle.setAlignment(HorizontalAlignment.LEFT);
      greyFormulaStyle.setVerticalAlignment(VerticalAlignment.CENTER);

      for (int col = 2; col <= 15; col++) {
        Cell cell = row.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        cell.setCellStyle(greyFormulaStyle);
      }

    }
  }

  public void addValidation(XSSFSheet sheet, List<MetricValueDto> metricsValueFromTheLastInstance, int counter, int k, List<String> headers,
      XSSFRow row, CellStyle numberStyle) {
    if (metricsValueFromTheLastInstance.get(counter).getFormat()
        .equals(MetricReportingFormatEnum.DATE)) {
      XSSFDataValidation dataValidation1 = getDateDataValidation(sheet, k);
      sheet.addValidationData(dataValidation1);
    }
    if (metricsValueFromTheLastInstance.get(counter).getFormat()
        .equals(MetricReportingFormatEnum.DECIMAL)) {
      XSSFDataValidation dataValidation2 = getDecimalDataValidation(sheet, k);
      sheet.addValidationData(dataValidation2);
      for (String header : headers) {
        row.createCell(headers.indexOf(header) + 2).setCellStyle(numberStyle);
      }
    }
    if (metricsValueFromTheLastInstance.get(counter).getFormat()
        .equals(MetricReportingFormatEnum.YES_NO)) {
      XSSFDataValidation dataValidation3 = getBooleanDataValidation(sheet, k);
      sheet.addValidationData(dataValidation3);
    }
    if (metricsValueFromTheLastInstance.get(counter).getFormat()
        .equals(MetricReportingFormatEnum.SELECTION)) {
      XSSFDataValidation dataValidation4 = getSelectionDataValidation(sheet, k, metricsValueFromTheLastInstance,
          counter);
      if (dataValidation4 != null) {
        sheet.addValidationData(dataValidation4);
      }
    }
  }

  public XSSFDataValidation getSelectionDataValidation(XSSFSheet sheet, int k, List<MetricValueDto> metricsValueFromTheLastInstance,
      int counter) {
    CellRangeAddressList addressList4 = new CellRangeAddressList(k, k, 2, 30);
    List<String> choiseList = metricsValueFromTheLastInstance.get(counter).getSuggestions();
    String[] choiceListvalidation = choiseList.toArray(new String[choiseList.size()]);
    XSSFDataValidation dataValidation4 = null;
    if (choiceListvalidation.length != 0) {
      XSSFDataValidationHelper dvHelper4 = new XSSFDataValidationHelper(sheet);
      XSSFDataValidationConstraint dvConstraint4 = (XSSFDataValidationConstraint) dvHelper4.createExplicitListConstraint(
          choiceListvalidation);
      dataValidation4 = (XSSFDataValidation) dvHelper4.createValidation(
          dvConstraint4, addressList4);
      dataValidation4.setSuppressDropDownArrow(true);
      dataValidation4.setShowErrorBox(true);
      dataValidation4.createErrorBox("Invalid Data",
          "Please provide valid data from the list.");
    }
    return dataValidation4;
  }

  public XSSFDataValidation getBooleanDataValidation(XSSFSheet sheet, int k) {
    CellRangeAddressList addressList3 = new CellRangeAddressList(k, k, 2, 30);
    XSSFDataValidationHelper dvHelper3 = new XSSFDataValidationHelper(sheet);
    XSSFDataValidationConstraint dvConstraint3 = (XSSFDataValidationConstraint) dvHelper3.createExplicitListConstraint(
        new String[]{"yes", "no"});
    XSSFDataValidation dataValidation3 = (XSSFDataValidation) dvHelper3.createValidation(
        dvConstraint3, addressList3);
    dataValidation3.setSuppressDropDownArrow(true);
    dataValidation3.setShowErrorBox(true);
    dataValidation3.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    return dataValidation3;
  }

  public XSSFDataValidation getDateDataValidation(XSSFSheet sheet, int k) {
    CellRangeAddressList addressList1 = new CellRangeAddressList(k, k, 2, 30);
    XSSFDataValidationHelper dvHelper = new XSSFDataValidationHelper(sheet);
    XSSFDataValidationConstraint dvConstraint = (XSSFDataValidationConstraint) dvHelper.createDateConstraint(
        OperatorType.BETWEEN, "10/10/1900", "10/10/2900",
        "dd/mm/yyyyy");
    ;
    XSSFDataValidationConstraint dvConstraint1 = (XSSFDataValidationConstraint) dvHelper.createDateConstraint(
        OperatorType.BETWEEN, "=DATE(1900,1,1)", "=DATE(2119,12,31)",
        "mm/dd/yyyyy");

    XSSFDataValidation dataValidation1 = (XSSFDataValidation) dvHelper.createValidation(
        dvConstraint1, addressList1);
    dataValidation1.setSuppressDropDownArrow(false);
    dataValidation1.setShowErrorBox(true);
    dataValidation1.createErrorBox("Invalid Data", "Please enter a date value.");
    return dataValidation1;
  }

  public XSSFDataValidation getDecimalDataValidation(XSSFSheet sheet, int k) {
    XSSFDataValidationHelper dvHelper = new XSSFDataValidationHelper(sheet);
    XSSFDataValidationConstraint dvConstraint2 = (XSSFDataValidationConstraint) dvHelper
        .createNumericConstraint(
            ValidationType.DECIMAL,
            OperatorType.BETWEEN,
            String.valueOf(Float.MIN_VALUE),
            String.valueOf(Float.MAX_VALUE)
        );
    CellRangeAddressList addressList2 = new CellRangeAddressList(k, k, 2, 30);
    XSSFDataValidation dataValidation2 = (XSSFDataValidation) dvHelper.createValidation(
        dvConstraint2, addressList2);
    dataValidation2.setSuppressDropDownArrow(false);
    dataValidation2.setShowErrorBox(true);
    dataValidation2.createErrorBox("Invalid Data", "Please enter a numeric value.");
    return dataValidation2;
  }

  public int addCellToTemplate(XSSFSheet sheet, int k, String lastTemplate, CellStyle templateHeaderStyle, List<String> headers,
      Map<String, List<Integer>> labelGroupsToRowIndex, String fakeGroupName) {
    XSSFRow templateRow = sheet.createRow(k);
    k++;
    XSSFCell templatecell = templateRow.createCell(0);
    templatecell.setCellValue(lastTemplate);
    setStyle(templateRow, templateHeaderStyle, headers.size() + 10);
    labelGroupsToRowIndex.put(fakeGroupName, new ArrayList<Integer>());
    labelGroupsToRowIndex.get(fakeGroupName).add(k);
    return k;
  }


  @Override
  public void setStyle(XSSFRow row, CellStyle style, int nbrOfPeriod) {
    for (int i = 0; i < nbrOfPeriod; i++) {
      if (row.getCell(i) == null) {
        row.createCell(i);
      }
      row.getCell(i).setCellStyle(style);
    }
  }

  @Override
  public DocumentDto exportMetricsTemplate(HttpServletRequest request, HttpServletResponse response,
      Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws DocumentNotFoundException, IOException {

    DealMetrics dealMetrics = metricsService.getMetricsByCompany(companyId,
        category, filter, modeType);
    Map<String, List<MetricValueDto>> metrics = dealMetrics.getExcelLikeData();
    if (metrics.size() == 0) {
      throw new RuntimeException("There is no Excel table in metrics window");
    }

    return this.constructExcelTemplate(metrics);
  }

  @Override
  public Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues) {
    return metricValueService.findAllMetricsLabel(metricsValues, true);
  }

  private List<MetricValueDto> findAllMetricsLabelFromLastInstance(
      List<List<MetricValueDto>> metricsValues) {
    return metricValueService.findAllMetricsLabelFromLastInstance(findAllMetricsLabel(metricsValues));
  }

  private CellStyle createCellStyle(HSSFWorkbook wb) {
    CellStyle style = wb.createCellStyle();
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    return style;
  }

  private CellStyle createNumberCellStyle(HSSFWorkbook wb) {
    CellStyle style = wb.createCellStyle();
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    style.setBorderLeft(BorderStyle.THIN);
    style.setBorderRight(BorderStyle.THIN);
    style.setBorderTop(BorderStyle.THIN);
    style.setBorderBottom(BorderStyle.THIN);
    return style;
  }

  private CellStyle createBlueHeaderStyle(HSSFWorkbook wb) {
    Font whiteFont = wb.createFont();
    whiteFont.setBold(false);
    whiteFont.setFontName("Arial");
    whiteFont.setBold(true);
    whiteFont.setFontHeightInPoints((short) 8);
    whiteFont.setColor(WHITE.index);
    CellStyle blueHeaderStyle = wb.createCellStyle();
    blueHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    blueHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
    blueHeaderStyle.setFillForegroundColor(DARK_TEAL.index);
    blueHeaderStyle.setBorderBottom(BorderStyle.THIN);
    blueHeaderStyle.setBorderTop(BorderStyle.THIN);
    blueHeaderStyle.setBorderRight(BorderStyle.THIN);
    blueHeaderStyle.setBorderLeft(BorderStyle.THIN);
    blueHeaderStyle.setFont(whiteFont);
    return blueHeaderStyle;
  }

  @Override
  public DocumentDto exportMetricTemplates(HttpServletRequest request, HttpServletResponse response,
      List<TemplateDto> templates) throws DocumentNotFoundException, IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xls";
    HSSFWorkbook wb = new HSSFWorkbook();
    wb.createSheet("ParamSheet");
    wb.createSheet("GlobalParams");
    CellStyle numberStyle = createNumberCellStyle(wb);
    Map<String, List<String>> globalParams = metricTemplateExportUtilsService.generateCompanyAndIdentifierParams();
    createGlobalOptionsReference(wb, globalParams);
    DataValidation validation = null;
    CellStyle style = createCellStyle(wb);
    CellStyle headerStyle = createBlueHeaderStyle(wb);
    for (TemplateDto templateDto : templates) {
      createExportMetricTemplatesSheet(templates, templateDto, wb, style, headerStyle, numberStyle);

    }
    wb.setSheetHidden(0, true);
    wb.setSheetHidden(1, true);
    DocumentDto documentDto = null;
    try {
      FileOutputStream fileOut = new FileOutputStream(filePath);
      wb.write(fileOut);
      fileOut.flush();
      fileOut.close();
      Document document = new Document("MetricTemplates.xls", uniqueName + ".xls", filePath);
      documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  private void createExportMetricTemplatesSheet(List<TemplateDto> templates, TemplateDto templateDto, HSSFWorkbook wb, CellStyle style,
      CellStyle headerStyle,
      CellStyle numberStyle) {
    DataValidation validation;
    HSSFSheet sheet = wb.createSheet(templateDto.getName());
    Map<String, List<String>> params = new HashMap<String, List<String>>();
    List<MetricValueDto> metrics = metricUtilsService.extractMetricsByTemplate(
        templateDto.getId());
    Row row = null;
    for (int i = 0; i < GLOBAL_HEADERS.size(); i++) {
      String referenceName = GLOBAL_HEADERS.get(i);
      row = sheet.createRow(i);
      Cell fieldCell = row.createCell(0);
      Cell valueCell = row.createCell(1);
      fieldCell.setCellStyle(style);
      valueCell.setCellStyle(style);
      fieldCell.setCellValue(GLOBAL_HEADERS.get(i));

      if (!NO_CONSTRAINT_GLOBAL_HEADERS.contains(GLOBAL_HEADERS.get(i))) {
        addMetricExportTemplateValidations(sheet, i, referenceName);
      }
      sheet.setColumnWidth(i, 5000);
    }
    row = sheet.createRow(GLOBAL_HEADERS.size() + 1);
    Cell headerCell = row.createCell(0);
    headerCell.setCellValue("Metric");
    headerCell.setCellStyle(headerStyle);

    for (int i = 0; i < metrics.size(); i++) {
      row = sheet.createRow(GLOBAL_HEADERS.size() + 2 + i);
      Cell fieldCell = row.createCell(0);
      Cell valueCell = row.createCell(1);
      fieldCell.setCellValue(metrics.get(i).getLabel());
      fieldCell.setCellStyle(style);
      valueCell.setCellStyle(style);
      if (metrics.get(i).getFormat().equals(MetricReportingFormatEnum.DECIMAL)) {
        for (int j = 1; j < 10; j++) {
          row.createCell(j).setCellStyle(numberStyle);
        }
      }
      if (metrics.get(i).getFormat().equals(MetricReportingFormatEnum.SELECTION)
          || metrics.get(i).getFormat().equals(MetricReportingFormatEnum.YES_NO)) {
        params.put(metrics.get(i).getLabel() + "_" + metrics.get(i).getGroup(),
            (metrics.get(i).getFormat().equals(MetricReportingFormatEnum.SELECTION))
                ? metrics.get(i).getSuggestions()
                : YES_NO_OPTIONS);
      }
    }
    createMetricOptionsReference(wb, params, templates.indexOf(templateDto));
    for (int i = 0; i < metrics.size(); i++) {
      if (metrics.get(i).getFormat().equals(MetricReportingFormatEnum.SELECTION)
          || metrics.get(i).getFormat().equals(MetricReportingFormatEnum.YES_NO)) {
        for (int c = 1; c < MIN_COLS; c++) {
          DataValidationHelper dvHelper = sheet.getDataValidationHelper();
          String reference = metrics.get(i).getLabel() + "_" + metrics.get(i).getGroup();
          DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint(
              reference.replace(" ", "_") + "_" + templates.indexOf(templateDto));
          CellRangeAddressList addressList = new CellRangeAddressList(
              GLOBAL_HEADERS.size() + 2 + i,
              GLOBAL_HEADERS.size() + 2 + i, 1, 10);
          validation = dvHelper.createValidation(dvConstraint, addressList);
          validation.setShowErrorBox(true);
          validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
          sheet.addValidationData(validation);
        }
      }
      sheet.setColumnWidth(i, 5000);
    }
  }

  public void addMetricExportTemplateValidations(HSSFSheet sheet, int i, String referenceName) {
    DataValidation validation;
    DataValidationHelper dvHelper = sheet.getDataValidationHelper();
    if (GLOBAL_HEADERS.get(i).contains(" ") || GLOBAL_HEADERS.get(i).contains("/")) {
      referenceName = GLOBAL_HEADERS.get(i)
          .replace(GLOBAL_HEADERS.get(i).contains(" ") ? " " : "/",
              "_");
    }
    DataValidationConstraint dvConstraint = dvHelper.createFormulaListConstraint(
        referenceName);
    CellRangeAddressList addressList = new CellRangeAddressList(i, i, 1, 10);
    validation = dvHelper.createValidation(dvConstraint, addressList);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    sheet.addValidationData(validation);

    dvConstraint = dvHelper.createFormulaListConstraint(
        "INDIRECT(SUBSTITUTE($B$" + (GLOBAL_HEADERS.indexOf("Period Type") + 1)
            + ",\" \",\"_\"))");
    addressList = new CellRangeAddressList(GLOBAL_HEADERS.indexOf("M/Q/HY/Annual"),
        GLOBAL_HEADERS.indexOf("M/Q/HY/Annual"), 1, 10);
    validation = dvHelper.createValidation(dvConstraint, addressList);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    sheet.addValidationData(validation);
  }

  private void createMetricOptionsReference(HSSFWorkbook workbook, Map<String, List<String>> params,
      int columnIndex) {
    HSSFSheet sheet = workbook.getSheet("ParamSheet");
    HSSFRow row;
    Name namedRange;
    String colLetter;
    String reference;

    int c = columnIndex;
    int r = 0;
    int initialRow = 2;
    for (String key : params.keySet()) {
      initialRow = (r == 0) ? initialRow : r + 2;
      row = sheet.getRow(r);
      if (row == null) {
        row = sheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
      List<String> items = params.get(key);
      for (String item : items) {
        row = sheet.getRow(r);
        if (row == null) {
          row = sheet.createRow(r);
        }
        r++;
        row.createCell(c).setCellValue(item);
      }
      colLetter = CellReference.convertNumToColString(c);
      namedRange = workbook.createName();
      namedRange.setNameName(key.replace(" ", "_") + "_" + columnIndex);
      reference = "ParamSheet!$" + colLetter + "$" + initialRow + ":$" + colLetter + "$" + r;
      namedRange.setRefersToFormula(reference);
    }
  }

  private void createGlobalOptionsReference(HSSFWorkbook workbook,
      Map<String, List<String>> params) {
    HSSFSheet sheet = workbook.getSheet("GlobalParams");
    HSSFRow row;
    Name namedRange;
    String colLetter;
    String reference;

    int c = 0;
    for (String key : params.keySet()) {
      int r = 0;
      row = sheet.getRow(r);
      if (row == null) {
        row = sheet.createRow(r);
      }
      r++;
      row.createCell(c).setCellValue(key);
      List<String> items = params.get(key);
      for (String item : items) {
        row = sheet.getRow(r);
        if (row == null) {
          row = sheet.createRow(r);
        }
        r++;
        row.createCell(c).setCellValue(item);
      }
      colLetter = CellReference.convertNumToColString(c);
      namedRange = workbook.createName();
      String referenceName = key;
      if (key.contains(" ") || key.contains("/")) {
        referenceName = key.replace(key.contains(" ") ? " " : "/", "_");
      }
      namedRange.setNameName(referenceName);
      reference = "GlobalParams!$" + colLetter + "$2:$" + colLetter + "$" + r;
      namedRange.setRefersToFormula(reference);
      c++;
    }
  }

  @Override
  public CellStyle createStyleFromRGBCode(XSSFWorkbook wb, char[] rgb) {
    XSSFCellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    byte[] rgbB = new byte[0];
    try {
      rgbB = Hex.decodeHex(rgb);
    } catch (DecoderException e) {
      logger.error("An error occurred", e);
    }
    XSSFColor color = new XSSFColor(rgbB, null);
    style.setFillForegroundColor(color);
    return style;
  }

  @Override
  public CellStyle createStyle(XSSFWorkbook wb, short colorIndex) {
    CellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillForegroundColor(colorIndex);
    return style;
  }

  @Override
  public DocumentDto exportMetricReviewsTemplate(HttpServletRequest request,
      HttpServletResponse response, Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws DocumentNotFoundException, IOException {

    DealMetrics dealMetrics = metricsService.getMetricsByCompany(companyId,
        category, filter, modeType);
    Map<String, List<MetricValueDto>> metrics = dealMetrics.getExcelLikeData();
    if (metrics.size() == 0) {
      throw new RuntimeException("There is no Excel table in metrics window");
    }
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    XSSFWorkbook wb = new XSSFWorkbook();
    DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
    DateFormat dateFormat2 = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    CellStyle sheetTitleStyle = createStyle(wb, LIGHT_YELLOW.index);
    for (MetricTemplateInstanceReviewInformationDto reviewInformationDto : filter.getReviews()) {
      String SheetTitle = dateFormat.format(reviewInformationDto.getDate());
      XSSFSheet sheet = wb.createSheet(SheetTitle);
      XSSFRow row1 = sheet.createRow(0);
      XSSFCell titleHeeaderCell = row1.createCell(0);
      titleHeeaderCell.setCellValue("Metrics Review");
      titleHeeaderCell.setCellStyle(sheetTitleStyle);
      XSSFRow row2 = sheet.createRow(1);
      XSSFCell dateCell = row2.createCell(0);
      dateCell.setCellValue("Date : " + dateFormat2.format(reviewInformationDto.getDate()));
      dateCell.setCellStyle(sheetTitleStyle);
      String description = "Description : " + reviewInformationDto.getDescription();
      sheet.createRow(DATA_ROW_NUM).createCell(0).setCellValue(Jsoup.parse(description).text());
      sheet.getRow(DATA_ROW_NUM).getCell(0).setCellStyle(sheetTitleStyle);
      creatSheet(metrics, wb, sheet);
    }
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("metricsTemplatesReviews.xlsx", uniqueName + ".xlsx",
        filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(document));

  }


}
