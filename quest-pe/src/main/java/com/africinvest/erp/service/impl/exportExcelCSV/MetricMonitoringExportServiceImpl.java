package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.IMetricMonitoringExportService;
import com.africinvest.erp.service.impl.MetricsMonitoringServiceImpl;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class MetricMonitoringExportServiceImpl implements IMetricMonitoringExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
  private final MetricsMonitoringServiceImpl metricsMonitoringService;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  public DocumentDto exportMetricMonitoring(MetricAggregationRequest request) {
    DocumentDto documentDto = new DocumentDto();

    try {
      List<MetricsAggregationDto> metricsAggregationDtos = metricsMonitoringService.getAggregationTable(
          request);
      documentDto = constructRecords(metricsAggregationDtos, request);

    } catch (IOException e) {
      logger.error("An error occurred", e);
    } catch (DecoderException d) {
      logger.error("An error occurred", d);
    }
    return documentDto;
  }

  private DocumentDto constructRecords(List<MetricsAggregationDto> metricAggregation,
      MetricAggregationRequest request) throws IOException, DecoderException {

    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    String sheetName = "Metric monitoring";
    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);

    XSSFWorkbook wb = new XSSFWorkbook();
    XSSFSheet sheet = wb.createSheet(sheetName);
    String groupBy = request.getGroupBy().toString();
    String operation = transform(request.getOperator().toString());
    int nbOfMetrics = request.getSelectedPeriodMetric().getSelectedMetrics().size();
    int nbOfPeriods = request.getSelectedPeriodMetric().getSelectedPeriods().size();

    CellStyle grayStyle = createStyleFromRGBCode(wb, "e6e8ea".toCharArray(),
        HorizontalAlignment.RIGHT.getCode());
    CellStyle whiteStyle = createStyle(wb, HSSFColor.WHITE.index);
    CellStyle blueHeaderStyle = createStyleFromRGBCode(wb, "3399CC".toCharArray(),
        HorizontalAlignment.CENTER.getCode());
    CellStyle metricsHeaderStyle = createStyleFromRGBCode(wb, "79b8d8".toCharArray(),
        HorizontalAlignment.CENTER.getCode());
    CellStyle metricsHeaderWithBorderStyle = createStyleWithBorder(wb, "79b8d8".toCharArray());
    CellStyle aggregationStyle = createStyleFromRGBCode(wb, "a7d3e9".toCharArray(),
        HorizontalAlignment.CENTER.getCode());
    CellStyle sheetTitleStyle = createStyle(wb, HSSFColor.LIGHT_YELLOW.index);
    CellStyle hAggrStyle = createStyleFromRGBCode(wb, "79b8d8".toCharArray(),
        HorizontalAlignment.CENTER.getCode());
    CellStyle footerAggrStyle = createStyleFromRGBCode(wb, "79b8d8".toCharArray(),
        HorizontalAlignment.CENTER.getCode());
    CellStyle footerAggregationWithBorderStyle = createStyleWithBorder(wb, "79b8d8".toCharArray());

    createSeetTitle(metricAggregation, format, sheet, sheetTitleStyle, groupBy, null);
    createTitleHeadersTable(request, sheet, groupBy, operation, metricsHeaderStyle,
        metricsHeaderWithBorderStyle, blueHeaderStyle);

    int nbOfCompanies = 1;
    int lastColumn = 6;
    for (int i = 0; i < metricAggregation.size() - 1; i++) {
      setTableData(wb, metricAggregation, request, sheet, operation, nbOfMetrics, nbOfPeriods,
          grayStyle, aggregationStyle, hAggrStyle, whiteStyle, nbOfCompanies, i);
      nbOfCompanies = nbOfCompanies + metricAggregation.get(i).getCompanies().size();
      lastColumn = lastColumn + nbOfCompanies + 1;
    }
    createAggregationFooter(metricAggregation,
        request.getSelectedPeriodMetric().getSelectedPeriods(),
        request.getSelectedPeriodMetric().getSelectedMetrics(), sheet, operation, nbOfCompanies,
        nbOfMetrics, nbOfPeriods, blueHeaderStyle, footerAggrStyle,
        footerAggregationWithBorderStyle);
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("metricsMonitoring.csv", uniqueName + ".xlsx", filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(document));
  }

  private void setTableData(XSSFWorkbook wb, List<MetricsAggregationDto> metricAggregation,
      MetricAggregationRequest request, XSSFSheet sheet, String operation, int nbOfMetrics,
      int nbOfPeriods, CellStyle grayStyle, CellStyle aggregationStyle, CellStyle hAggrStyle,
      CellStyle whiteStyle, int nbOfCompanies, int i) {
    CellStyle aggregationWithBorderStyle = null;
    CellStyle grayLeftAlignStyle = null;
    try {
      aggregationWithBorderStyle = createStyleWithBorder(wb, "a7d3e9".toCharArray());
      grayLeftAlignStyle = createStyleGrayLeftAlign(wb);
    } catch (DecoderException e) {
      logger.error("An error occurred", e);
    }
    for (int j = 0; j < metricAggregation.get(i).getCompanies().size(); j++) {
      XSSFRow dataCompanyMetricsRow = sheet.createRow(6 + i + j + nbOfCompanies);
      if (j == 0) {
        int firstRowIndex = 6 + i + j + nbOfCompanies;
        sheet.addMergedRegion(new CellRangeAddress(firstRowIndex,
            firstRowIndex + metricAggregation.get(i).getCompanies().size(), 0, 0));
        XSSFCell groupByCell = dataCompanyMetricsRow.createCell(0);
        groupByCell.setCellValue(metricAggregation.get(i).getGroupName());
        if (i % 2 != 0) {
          groupByCell.setCellStyle(grayLeftAlignStyle);
        }
      }
      XSSFCell companyCell = dataCompanyMetricsRow.createCell(1);
      companyCell.setCellValue(metricAggregation.get(i).getCompanies().get(j).getLabel());
      if (j % 2 != 0) {
        companyCell.setCellStyle(grayLeftAlignStyle);
      }
      setMetricsAndHAggregationValues(wb, metricAggregation,
          request.getSelectedPeriodMetric().getSelectedPeriods(),
          request.getSelectedPeriodMetric().getSelectedMetrics(), i, j, dataCompanyMetricsRow,
          nbOfMetrics, nbOfPeriods, aggregationStyle, grayStyle, whiteStyle);
    }
    XSSFRow vAggregationRow = sheet.createRow(
        6 + i + nbOfCompanies + metricAggregation.get(i).getCompanies().size());
    XSSFCell operationCell = vAggregationRow.createCell(1);
    operationCell.setCellValue(operation);
    operationCell.setCellStyle(aggregationStyle);
    setVerticalAndHAggregationValues(metricAggregation,
        request.getSelectedPeriodMetric().getSelectedPeriods(),
        request.getSelectedPeriodMetric().getSelectedMetrics(), i, vAggregationRow, nbOfMetrics,
        nbOfPeriods, aggregationStyle, aggregationWithBorderStyle, hAggrStyle);
  }

  private void createTitleHeadersTable(MetricAggregationRequest request, XSSFSheet sheet,
      String groupBy, String operation, CellStyle metricsHeaderStyle,
      CellStyle metricsHeaderWithBorderStyle, CellStyle headerStyle) {
    XSSFRow periodRow = sheet.createRow(5);
    XSSFRow titleRow2 = sheet.createRow(6);
    int periodIndex = 2;
    int selectedMetricsNumber = request.getSelectedPeriodMetric().getSelectedMetrics().size();
    XSSFCell groupByTitleCell = titleRow2.createCell(0);
    groupByTitleCell.setCellValue(groupBy);
    groupByTitleCell.setCellStyle(headerStyle);
    XSSFCell companyTitleCell = titleRow2.createCell(1);
    companyTitleCell.setCellValue("Company");
    companyTitleCell.setCellStyle(headerStyle);
    for (String period : request.getSelectedPeriodMetric().getSelectedPeriods()) {
      int indexOfPeriod = request.getSelectedPeriodMetric().getSelectedPeriods().indexOf(period);
      int firstColIndex = 2 + indexOfPeriod + (selectedMetricsNumber - 1) * indexOfPeriod;
      sheet.addMergedRegion(
          new CellRangeAddress(5, 5, firstColIndex, firstColIndex + selectedMetricsNumber - 1));
      XSSFCell periodCell = periodRow.createCell(periodIndex);
      periodCell.setCellValue(period);
      periodCell.setCellStyle(headerStyle);
      for (MetricInfo metric : request.getSelectedPeriodMetric().getSelectedMetrics()) {
        sheet.setColumnWidth(periodIndex, 3000);
        XSSFCell metricCell = titleRow2.createCell(periodIndex);
        metricCell.setCellValue(metric.getLabel());
        if (request.getSelectedPeriodMetric().getSelectedMetrics().indexOf(metric) == 0) {
          metricCell.setCellStyle(metricsHeaderWithBorderStyle);
        } else {
          metricCell.setCellStyle(metricsHeaderStyle);
        }
        periodIndex++;
      }
    }
    XSSFCell hAggregationTitleCell = titleRow2.createCell(periodIndex);
    hAggregationTitleCell.setCellValue(operation);
    hAggregationTitleCell.setCellStyle(headerStyle);
  }

  private void createAggregationFooter(List<MetricsAggregationDto> metricAggregation,
      List<String> periods, List<MetricInfo> metrics, XSSFSheet sheet, String operation,
      int nbOfCompanies, int nbOfRequestedMetrics, int nbOfRequestedPeriods,
      CellStyle hAggregationStyle, CellStyle footerAggrStyle,
      CellStyle footerAggregationWithBorderStyle) {
    XSSFRow vFooterAggregationRow = sheet.createRow(
        6 + nbOfCompanies + metricAggregation.size() - 1);
    XSSFCell operationCell = vFooterAggregationRow.createCell(1);
    operationCell.setCellValue(operation);
    operationCell.setCellStyle(footerAggrStyle);
    XSSFCell operationCell2 = vFooterAggregationRow.createCell(0);
    operationCell2.setCellValue(operation);
    operationCell2.setCellStyle(footerAggrStyle);
    List<MetricsAggregationPeriod> metricsAggregationPeriodList = metricAggregation.get(
        metricAggregation.size() - 1).getVAggregation().getPeriods();
    writeMetrics(periods, metrics, vFooterAggregationRow, nbOfRequestedMetrics,
        metricsAggregationPeriodList);
    setCellStyle(nbOfRequestedMetrics, nbOfRequestedPeriods, footerAggrStyle,
        footerAggregationWithBorderStyle, vFooterAggregationRow);

    XSSFCell hAggregationCell = vFooterAggregationRow.createCell(
        2 + nbOfRequestedMetrics * nbOfRequestedPeriods);
    String value = metricAggregation.get(metricAggregation.size() - 1).getVAggregation()
        .getHAggregation().getValue();
    setHAggregationValue(hAggregationStyle, hAggregationCell, value);
  }

  private void setHAggregationValue(CellStyle hAggregationStyle, XSSFCell hAggregationCell,
      String value) {
    boolean hasValue = !value.equalsIgnoreCase("null");
    if (hasValue) {
      hAggregationCell.setCellValue(df.format(Long.valueOf(value)));
    }
    hAggregationCell.setCellStyle(hAggregationStyle);
  }

  private void setCellStyle(int nbOfMetrics, int nbOfPeriods, CellStyle style,
      CellStyle styleWithBorder, XSSFRow row) {
    for (int i = 2; i < 2 + nbOfMetrics * nbOfPeriods; i++) {
      boolean hasValue = row.getCell(i) != null;
      if (!hasValue) {
        row.createCell(i);
      }
      if ((i - 2) % nbOfMetrics == 0 && i != 1 + nbOfMetrics * nbOfPeriods) {
        row.getCell(i).setCellStyle(styleWithBorder);
      } else {
        row.getCell(i).setCellStyle(style);
      }

    }
  }

  private void setVerticalAndHAggregationValues(List<MetricsAggregationDto> metricAggregation,
      List<String> periods, List<MetricInfo> metrics, int i, XSSFRow vAggregationRow,
      int nbOfRequestedMetrics, int nbOfRequestedPeriods, CellStyle aggregationStyle,
      CellStyle aggregationWithBorderStyle, CellStyle hAggrStyle) {
    List<MetricsAggregationPeriod> metricsAggregationPeriodList = metricAggregation.get(i)
        .getVAggregation().getPeriods();
    writeMetrics(periods, metrics, vAggregationRow, nbOfRequestedMetrics,
        metricsAggregationPeriodList);
    setCellStyle(nbOfRequestedMetrics, nbOfRequestedPeriods, aggregationStyle,
        aggregationWithBorderStyle, vAggregationRow);
    XSSFCell vAggregationCell = vAggregationRow.createCell(
        2 + nbOfRequestedMetrics * nbOfRequestedPeriods);
    setHAggregationValue(hAggrStyle, vAggregationCell,
        metricAggregation.get(i).getVAggregation().getHAggregation().getValue());
  }

  private void setMetricsAndHAggregationValues(XSSFWorkbook wb,
      List<MetricsAggregationDto> metricAggregation, List<String> periods, List<MetricInfo> metrics,
      int i, int j, XSSFRow dataCompanyMetricsRow, int nbOfRequestedMetrics,
      int nbOfRequestedPeriods, CellStyle aggregationStyle, CellStyle firstRowColorStyle,
      CellStyle secondRowColorStyle) {
    List<MetricsAggregationPeriod> metricsAggregationPeriodList = metricAggregation.get(i)
        .getCompanies().get(j).getPeriods();
    writeMetrics(periods, metrics, dataCompanyMetricsRow, nbOfRequestedMetrics,
        metricsAggregationPeriodList);
    CellStyle grayWithBorderStyle = null;
    CellStyle grayStyle = null;
    try {
      grayWithBorderStyle = createStyleWithBorder(wb, "e6e8ea".toCharArray());
      grayStyle = createStyleFromRGBCode(wb, "e6e8eaf0".toCharArray(),
          HorizontalAlignment.CENTER.getCode());
      secondRowColorStyle = createStyleFromRGBCode(wb, "ffffff".toCharArray(),
          HorizontalAlignment.CENTER.getCode());
    } catch (DecoderException e) {
      logger.error("An error occurred", e);
    }
    CellStyle whiteWithBorderStyle = createStyleWithBorder(wb, HSSFColor.WHITE.index);
    if (j % 2 != 0) {
      setCellStyle(nbOfRequestedMetrics, nbOfRequestedPeriods, grayStyle, grayWithBorderStyle,
          dataCompanyMetricsRow);
    } else {
      setCellStyle(nbOfRequestedMetrics, nbOfRequestedPeriods, secondRowColorStyle,
          whiteWithBorderStyle, dataCompanyMetricsRow);
    }
    XSSFCell hAggregationCell = dataCompanyMetricsRow.createCell(
        2 + nbOfRequestedMetrics * nbOfRequestedPeriods);
    setHAggregationValue(aggregationStyle, hAggregationCell,
        metricAggregation.get(i).getCompanies().get(j).getHAggregation().getValue());
  }

  private void writeMetrics(List<String> periods, List<MetricInfo> metrics,
      XSSFRow dataCompanyMetricsRow, int nbOfRequestedMetrics,
      List<MetricsAggregationPeriod> metricsAggregationPeriodList) {
    int k = 2;
    for (int n = 0; n < periods.size(); n++) {
      String periodLabel = periods.get(n);
      List<MetricsAggregationPeriod> sortedPeriods = metricsAggregationPeriodList.stream()
          .filter(p -> p.getLabel().equalsIgnoreCase(periodLabel))
          .collect(Collectors.toList());
      if (sortedPeriods != null && !sortedPeriods.isEmpty()) {
        MetricsAggregationPeriod sortedPeriod = sortedPeriods.get(0);
        for (int l = 0; l < metrics.size(); l++) {
          String metricLabel = metrics.get(l).getLabel();
          List<MetricsAggregationCell> aggregationCells = sortedPeriod.getMetrics().stream()
              .filter(m -> m.getLabel().equalsIgnoreCase(metricLabel)).collect(Collectors.toList());
          if (aggregationCells != null && !aggregationCells.isEmpty()) {
            MetricsAggregationCell sortedMetric = aggregationCells.get(0);
            XSSFCell metricCell = dataCompanyMetricsRow.createCell(k);
            if (!sortedMetric.getValue().isEmpty() && sortedMetric.getValue() != null
                && !sortedMetric.getValue().equalsIgnoreCase("null")) {
              metricCell.setCellValue(df.format(Long.valueOf(sortedMetric.getValue())));
            }
            k++;
          } else {
            k++;
          }
        }
      } else {
        k += metrics.size();
      }
    }
  }

  private void createSeetTitle(List<MetricsAggregationDto> request, SimpleDateFormat format,
      XSSFSheet sheet, CellStyle sheetTitleStyle, String groupBy, String Operator) {
    XSSFRow row1 = sheet.createRow(0);
    XSSFCell title = row1.createCell(0);
    title.setCellValue("Metric Monitoring");
    title.setCellStyle(sheetTitleStyle);
    XSSFRow row2 = sheet.createRow(1);
    XSSFCell dateCell = row2.createCell(0);
    dateCell.setCellValue("Date : " + format.format(new Date()));
    dateCell.setCellStyle(sheetTitleStyle);
    XSSFRow row3 = sheet.createRow(2);
    XSSFCell sheetTitleCell = row3.createCell(0);
    sheetTitleCell.setCellValue("Metric Monitoring gouped by " + groupBy);
    sheetTitleCell.setCellStyle(sheetTitleStyle);
    sheet.setColumnWidth(0, 6000);
    sheet.setColumnWidth(1, 6000);
  }

  public CellStyle createStyle(XSSFWorkbook wb, short colorIndex) {
    CellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.LEFT);
    style.setFillForegroundColor(colorIndex);
    return style;
  }

  public CellStyle createStyleFromRGBCode(XSSFWorkbook wb, char[] rgb, short alignment)
      throws DecoderException {
    XSSFCellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.forInt(alignment));
    //style.setAlignment(CellStyle.ALIGN_LEFT);
    byte[] rgbB = Hex.decodeHex(rgb);
    XSSFColor color = new XSSFColor(rgbB, null);
    style.setFillForegroundColor(color);
    return style;
  }

  public CellStyle createStyleWithBorder(XSSFWorkbook wb, char[] rgb) throws DecoderException {
    XSSFCellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    byte[] rgbB = Hex.decodeHex(rgb);
    XSSFColor color = new XSSFColor(rgbB, null);
    style.setFillForegroundColor(color);
    style.setBorderLeft(BorderStyle.THIN);
    return style;
  }

  public CellStyle createStyleGrayLeftAlign(XSSFWorkbook wb) throws DecoderException {
    XSSFCellStyle cellStyle = wb.createCellStyle();
    cellStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(230, 232, 234)));
    cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    cellStyle.setAlignment(HorizontalAlignment.LEFT);

    return cellStyle;
  }

  public CellStyle createStyleWithBorder(XSSFWorkbook wb, short colorIndex) {
    CellStyle style = wb.createCellStyle();
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    style.setAlignment(HorizontalAlignment.CENTER);
    style.setFillForegroundColor(colorIndex);
    style.setBorderLeft(BorderStyle.THIN);
    return style;
  }

  private String transform(String operator) {
    String result = "";
    switch (operator) {
      case "AVG":
        result = "Average";
        break;
      case "MAX":
        result = "Maximum";
        break;
      case "MIN":
        result = "Minimum";
        break;
      case "SUM":
        result = "Summation";
        break;
      default:
        System.out.println("Operator not supported: " + operator);
    }
    return result;
  }

}
