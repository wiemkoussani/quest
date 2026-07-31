package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IMetricExchangeRateService;
import com.africinvest.erp.service.exportExcelCSV.IMetricExportService;
import com.africinvest.erp.service.exportExcelCSV.IMetricTemplateExportService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MetricExportServiceImpl implements IMetricExportService {

  public static final int FONT_HEIGHT_POINTS = 10;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final IDealMetricsService metricsService;
  private final IMetricExchangeRateService metricExchangeRateService;
  private final IMetricTemplateExportService metricTemplateExportService;

  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  public DocumentDto exportMetrics(HttpServletRequest request, HttpServletResponse response,
      Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws IOException {
    DealMetrics dealMetrics = metricsService.getMetricsByCompany(companyId, category,
        filter, modeType);
    Map<String, List<MetricValueDto>> metrics = dealMetrics.getExcelLikeData();
    String currency = metricExchangeRateService.getMetricsCurrency(filter.getDealMetricInfo());
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = this.constructExcelRecords(metrics, currency);

    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  public DocumentDto constructExcelRecords(Map<String, List<MetricValueDto>> metrics,
      String currency)
      throws IOException {

    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".xlsx";
    XSSFWorkbook wb = new XSSFWorkbook();
    String headerStyleRGBCode = "d0e3ec";
    CellStyle numberStyle = wb.createCellStyle();
    numberStyle.setAlignment(HorizontalAlignment.CENTER);
    Font font = wb.createFont();
    font.setBold(true);
    numberStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("#,##0.00"));
    CellStyle blueHeaderStyle = metricTemplateExportService.createStyleFromRGBCode(wb, "dfecf1".toCharArray());
    Font font2 = wb.createFont();
    font2.setFontHeightInPoints((short) FONT_HEIGHT_POINTS);
    blueHeaderStyle.setFont(font2);
    CellStyle templateHeaderStyle = metricTemplateExportService.createStyleFromRGBCode(wb, headerStyleRGBCode.toCharArray());
    templateHeaderStyle.setFont(font2);
    CellStyle groupHeaderStyle = metricTemplateExportService.createStyleFromRGBCode(wb, "dfecf1".toCharArray());
    XSSFSheet sheet = wb.createSheet("Metrics");
    DecimalFormat percentageFormat = new DecimalFormat("###.##%");

    SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    CellStyle sheetTitleStyle = metricTemplateExportService.createStyle(wb, HSSFColor.LIGHT_YELLOW.index);
    /* sheet title */
    XSSFRow row1 = sheet.createRow(0);
    XSSFCell titleHeeaderCell = row1.createCell(0);
    titleHeeaderCell.setCellValue("Metrics");
    titleHeeaderCell.setCellStyle(sheetTitleStyle);
    XSSFRow row2 = sheet.createRow(1);
    XSSFCell dateCell = row2.createCell(0);
    dateCell.setCellValue("Date : " + format.format(new Date()));
    dateCell.setCellStyle(sheetTitleStyle);
    XSSFRow row3 = sheet.createRow(2);
    XSSFCell currencyCell = row3.createCell(0);
    currency = currency != null ? currency : "Undefined";
    currencyCell.setCellValue("Currency : " + currency);
    currencyCell.setCellStyle(sheetTitleStyle);

    metrics = metrics.entrySet()
        .stream()
        .filter(entry -> !entry.getKey().isEmpty())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1,
            LinkedHashMap::new));

    List<String> keyList = new ArrayList<>(metrics.keySet());

    List<String> headers = createHeaderRow(sheet, keyList, blueHeaderStyle);

    List<List<MetricValueDto>> metricsValues = new ArrayList<>();
    for (int i = keyList.size() - 1; i >= 0; i--) {
      metricsValues.add(metrics.get(keyList.get(i)));
    }

    Map<String, List<String>> labelTemplateList = metricTemplateExportService.findAllMetricsLabel(metricsValues);
    List<String> labelMetricList = new ArrayList<>();
    List<List<MetricValueDto>> newMetricsValues = buildAllValueMetricList(metricsValues,
        labelTemplateList);

    for (Map.Entry<String, List<String>> entry : labelTemplateList.entrySet()) {
      labelMetricList.add(entry.getKey());
    }
    insertMetricValuesInSheet(labelTemplateList, newMetricsValues, sheet, templateHeaderStyle, headers, groupHeaderStyle, labelMetricList,
        percentageFormat);
    sheet.autoSizeColumn(0);
    FileOutputStream fileOut = new FileOutputStream(filePath);
    wb.write(fileOut);
    fileOut.flush();
    fileOut.close();
    Document document = new Document("Metrics.xlsx", uniqueName + ".xlsx", filePath);
    return documentMapper.documentToDocumentDto(documentRepository.save(document));

  }

  public void insertMetricValuesInSheet(Map<String, List<String>> labelTemplateList, List<List<MetricValueDto>> newMetricsValues,
      XSSFSheet sheet,
      CellStyle templateHeaderStyle, List<String> headers, CellStyle groupHeaderStyle, List<String> labelMetricList,
      DecimalFormat percentageFormat) {

    int k = 7;
    int counter = 0;
    String lastTemplate = "";
    String lastGroup = "";
    for (Map.Entry<String, List<String>> entry : labelTemplateList.entrySet()) {
      int j = 0;
      for (List<MetricValueDto> dtoList : newMetricsValues) {
        if (k == 7) {
          lastTemplate = entry.getValue().get(0);
          lastGroup = entry.getValue().get(1);
          k = addCell(sheet, k, lastTemplate, templateHeaderStyle, headers, lastGroup, groupHeaderStyle);
        }
        if (j == 0 && k != 9) {
          if (!entry.getValue().get(0).equals(lastTemplate)) {
            lastTemplate = entry.getValue().get(0);
            lastGroup = entry.getValue().get(1);
            k = addCell(sheet, k, lastTemplate, templateHeaderStyle, headers, lastGroup, groupHeaderStyle);
          } else if (!entry.getValue().get(1).equals(lastGroup)) {
            lastGroup = entry.getValue().get(1);
            XSSFRow groupRow = sheet.createRow(k);
            k++;
            XSSFCell groupCell = groupRow.createCell(0);
            groupCell.setCellValue(lastGroup);
            metricTemplateExportService.setStyle(groupRow, groupHeaderStyle, headers.size());
          }
        }

        XSSFRow row = sheet.getRow(k);
        if (sheet.getRow(k) == null) {
          row = sheet.createRow(k);
        }
        if (j == 0) {
          XSSFCell labelCell = row.createCell(j);
          String label = labelMetricList.get(counter);
          if (labelMetricList.get(counter).indexOf("(#") > 0) {
            label = labelMetricList.get(counter)
                .substring(0, labelMetricList.get(counter).indexOf("(#"));
          }
          labelCell.setCellValue(label);
          j++;
        }

        if (dtoList.get(counter).getValue() != null
            && dtoList.get(counter).getFormat().equals(MetricReportingFormatEnum.DATE)) {
          createDateCell(dtoList, counter, row, j);
        } else if (dtoList.get(counter).getValue() != null
            && dtoList.get(counter).getFormat().equals(MetricReportingFormatEnum.TEXT)) {
          createTextCell(dtoList, counter, row, j);
        } else if (dtoList.get(counter).getValue() != null
            && dtoList.get(counter).getFormat().equals(MetricReportingFormatEnum.DECIMAL)) {
          createDecimalCell(dtoList, counter, row, j, percentageFormat);
        } else {
          row.createCell(j).setCellValue(dtoList.get(counter).getValue());
        }
        j++;
      }
      k++;
      counter++;
    }
  }

  public void createDecimalCell(List<MetricValueDto> dtoList, int counter, XSSFRow row, int j, DecimalFormat percentageFormat) {
    if (dtoList.get(counter).getValue() != null && !dtoList.get(counter).getValue()
        .equalsIgnoreCase("null")) {
      if (dtoList.get(counter).isPercentage()) {
        row.createCell(j).setCellValue(
            percentageFormat.format(Float.valueOf(dtoList.get(counter).getValue())));
      } else {
        row.createCell(j)
            .setCellValue(df.format(Float.valueOf(dtoList.get(counter).getValue())));
      }
    }
  }

  public void createTextCell(List<MetricValueDto> dtoList, int counter, XSSFRow row, int j) {
    org.jsoup.nodes.Document doc = Jsoup.parse(dtoList.get(counter).getValue());
    String description = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    row.createCell(j).setCellValue(description);
  }

  public void createDateCell(List<MetricValueDto> dtoList, int counter, XSSFRow row, int j) {
    try {
      SimpleDateFormat sdfSource = new SimpleDateFormat("yyyy-MM-dd'T'hh:mm:ss'.000Z'");
      Date date = sdfSource.parse(dtoList.get(counter).getValue());
      SimpleDateFormat sdfDestination = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      String strDate = sdfDestination.format(date);
      row.createCell(j).setCellValue(strDate);
    } catch (ParseException pe) {
      System.out.println("Parse Exception : " + pe);
    }
  }

  private List<String> createHeaderRow(XSSFSheet sheet, List<String> keyList, CellStyle blueHeaderStyle) {
    XSSFRow headersRow = sheet.createRow(6);

    List<String> headers = new ArrayList<>();

    headers.add("Metrics");

    for (int i = keyList.size() - 1; i >= 0; i--) {
      headers.add(keyList.get(i));
    }

    for (String period : headers) {
      headersRow.createCell(headers.indexOf(period)).setCellValue(period);
    }
    metricTemplateExportService.setStyle(headersRow, blueHeaderStyle, headers.size());
    return headers;
  }

  public List<List<MetricValueDto>> buildAllValueMetricList(
      List<List<MetricValueDto>> metricsValues,
      Map<String, List<String>> labelTemplateList) {
    List<List<MetricValueDto>> newMetricsValues = new ArrayList<>();
    for (List<MetricValueDto> dtoList : metricsValues) {
      List<MetricValueDto> metricValueDtoList = new ArrayList<>();
      for (String label : labelTemplateList.keySet()) {
        MetricValueDto metV = new MetricValueDto();
        metV.setLabel(label);
        metV.setLabel(label);
        for (MetricValueDto mv : dtoList) {
          String newLabel = mv.getLabel() + " (#" + mv.getTemplate() + "#)";
          String newLabelwithGroup =
              mv.getLabel() + " (#" + mv.getTemplate() + " " + mv.getGroup() + "#)";
          metV.setTemplate(mv.getTemplate());
          metV.setGroup(mv.getGroup());
          if (mv.getLabel().equals(label)) {
            if (labelTemplateList.get(label).contains(mv.getTemplate())) {
              metV = mv;
              break;
            }
          } else if (newLabel.equals(label)) {
            if (labelTemplateList.get(label).contains(mv.getTemplate())) {
              metV = mv;
              break;
            }
          } else if (newLabelwithGroup.equals(label)) {
            if (labelTemplateList.get(label).contains(mv.getTemplate())) {
              metV = mv;
              break;
            }
          }
        }
        metricValueDtoList.add(metV);
      }
      newMetricsValues.add(metricValueDtoList);
    }
    // ---------set format-----------
    if (!newMetricsValues.get(0).isEmpty()) {
      for (int i = 0; i < newMetricsValues.get(0).size(); i++) {
        MetricReportingFormatEnum format = null;
        for (List<MetricValueDto> metricsVl : newMetricsValues) {
          if (metricsVl.get(i).getFormat() != null) {
            format = metricsVl.get(i).getFormat();
            break;
          }
        }
        for (List<MetricValueDto> metricsVl : newMetricsValues) {
          metricsVl.get(i).setFormat(format);
        }
      }
    }
    // ---------set Selections-----------
    if (!newMetricsValues.get(0).isEmpty()) {
      for (int i = 0; i < newMetricsValues.get(0).size(); i++) {
        List<String> selections = new ArrayList<>();
        for (List<MetricValueDto> metricsVl : newMetricsValues) {
          if (metricsVl.get(i).getSuggestions().size() != 0) {
            selections = metricsVl.get(i).getSuggestions();
            break;
          }
        }
        for (List<MetricValueDto> metricsVl : newMetricsValues) {
          metricsVl.get(i).setSuggestions(selections);
        }
      }
    }
    return newMetricsValues;
  }

  public int addCell(XSSFSheet sheet, int k, String lastTemplate, CellStyle templateHeaderStyle, List<String> headers, String lastGroup,
      CellStyle groupHeaderStyle) {
    XSSFRow templateRow = sheet.createRow(k);
    k++;
    XSSFCell templatecell = templateRow.createCell(0);
    templatecell.setCellValue(lastTemplate);
    metricTemplateExportService.setStyle(templateRow, templateHeaderStyle, headers.size());
    XSSFRow groupRow = sheet.createRow(k);
    k++;
    XSSFCell groupCell = groupRow.createCell(0);
    groupCell.setCellValue(lastGroup);
    metricTemplateExportService.setStyle(groupRow, groupHeaderStyle, headers.size());
    return k;
  }


}
