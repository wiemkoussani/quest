package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.ImportResultAndMessage;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricIdentifierDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.Deliverables.*;
import com.africinvest.erp.service.importExcel.IMetricNotificationService;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import com.africinvest.erp.service.importExcel.ITemplateDataImportConverterService;
import com.africinvest.erp.service.importExcel.ITemplateDataImportExtractorService;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MetricTemplateInstanceDataImportServiceImpl implements IMetricTemplateInstanceDataImportService {

  private final static int METRIC_GLOBAL_HEADERS_MAX_ROWS = 7;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final TemplateDataRepository templateDataRepository;
  private final TemplateInstanceRepository templateInstanceRepository;
  private final CompanyRepository companyRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final NotificationRepository notificationRepository;
  private final OrderedParameterRepository orderedParameterRepository;
  @Lazy
  private final IDealMetricsService dealMetricsService;
  @Lazy
  private final IMetricUtilsService metricUtilsService;
  private final ITemplateDataImportConverterService templateDataImportConverterService;
  private final ITemplateDataImportExtractorService templateDataImportExtractorService;
  private final ICompanyMetricsConfigurationService companyMetricsConfigurationService;
  private final ICompanyMetricService companyMetricService;
  private final IMetricNotificationService metricNotificationService;
  private final IMetricValueService metricValueService;

  @Override
  @Transactional
  public void importMetricTemplateInstance(File file, AIUser user, String category, Long companyId,
      MetricFilterDto filter) {
    FileInputStream fileInputStream = null;
    try {
      fileInputStream = new FileInputStream(file);
      ImportResultAndMessage resultAndMessage = sheetsToMetricTemplateInstancesList(file, user,
          fileInputStream, category, companyId, filter);
      List<MetricTemplateInstance> metricTemplateInstanceList = resultAndMessage.getMetricTemplateInstanceList();
      metricTemplateInstanceRepository.saveAll(metricTemplateInstanceList);
      if (resultAndMessage.getNotificationMessage() != null
          && resultAndMessage.getNotificationMessage() != "") {
        metricNotificationService.sendSuccessNotification(file, user, "Metrics Import",
            resultAndMessage.getNotificationMessage());
      } else {
        metricNotificationService.sendSuccessNotification(file, user, "Metrics Import");
      }
    } catch (DeliverableException e) {
      metricNotificationService.sendErrorNotification(e.generateDescription(), user);
    } catch (ResultNotFoundException | NotUniqueResultException e) {
      metricNotificationService.sendErrorNotification(e.getMessage(), user);
    } catch (FileNotFoundException e) {
      metricNotificationService.sendErrorNotification("Error file no found", user);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    } finally {
      IOUtils.closeQuietly(fileInputStream);
    }

  }

  private ImportResultAndMessage sheetsToMetricTemplateInstancesList(File file, AIUser user,
      FileInputStream fileInputStream, String category, Long companyId, MetricFilterDto filter)
      throws IOException, DeliverableException, ResultNotFoundException, NotUniqueResultException {
    List<MetricTemplateInstance> result = new ArrayList<>();
    XSSFWorkbook workbook = new XSSFWorkbook(fileInputStream);
    Company company = companyRepository.findById(companyId).orElse(null);

    DealMetrics dealMetrics = dealMetricsService.getMetricsByCompany(companyId,
        category, filter, QuestAppTypeEnum.ERP);
    String informationNotification = "";
    Map<String, List<MetricValueDto>> metrics = dealMetrics.getExcelLikeData();
    metricNotificationService.sendNoMetricsNotification(user, metrics);
    List<List<MetricValueDto>> metricsValues = new ArrayList<>();
    metricsValues.addAll(metrics.values());
    List<MetricValueDto> metricsValueFromTheLastInstance = findAllMetricsLabelFromLastInstance(
        metricsValues);
    Map<String, List<String>> metricLabelToTemplateGroupLabels = findAllMetricsLabel(metricsValues);
    List<String> fullTemplates = new ArrayList<>();
    List<String> labelTemplateListFromTheLastInstance = new ArrayList<>();
    for (MetricValueDto metric : metricsValueFromTheLastInstance) {
      fullTemplates.add(metric.getTemplate());
      if (!labelTemplateListFromTheLastInstance.contains(metric.getTemplate())) {
        labelTemplateListFromTheLastInstance.add(metric.getTemplate());
      }
    }

    XSSFSheet sheet = workbook.getSheetAt(0);
    List<String> templateGroupLabels = extractNamesFromMap(metricLabelToTemplateGroupLabels);
    List<Integer> groupPositions = extractGroupPositionsFromLabelList(templateGroupLabels);

    for (int c = 2; c < sheet.getRow(6).getLastCellNum(); c++) {
      if (sheet.getRow(6).getCell(c) == null
          || sheet.getRow(6).getCell(c).getCellType() == Cell.CELL_TYPE_BLANK) {
        break;
      }

      int begin = 8;
      int end = begin;
      String templateFullPeriodIdentifier;
      if (sheet.getRow(6).getCell(c).getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
        int numericValaue = (int) Math.round(sheet.getRow(6).getCell(c).getNumericCellValue());
        templateFullPeriodIdentifier = String.valueOf(numericValaue);
      } else {
        templateFullPeriodIdentifier = sheet.getRow(6).getCell(c).getStringCellValue();
      }

      for (String template : labelTemplateListFromTheLastInstance) {

        informationNotification = iterateEnteredTemplate(file, companyId, result, company,
            informationNotification, metricsValueFromTheLastInstance, templateGroupLabels, sheet, c,
            templateFullPeriodIdentifier, template, groupPositions);
      }
    }
    setPeriodIdentifiersToExcelLikeTable(category, companyId, metrics, sheet);
    ImportResultAndMessage resultAndMessage = new ImportResultAndMessage();
    resultAndMessage.setMetricTemplateInstanceList(result);
    resultAndMessage.setNotificationMessage(informationNotification);
    return resultAndMessage;
  }

  private String iterateEnteredTemplate(File file, Long companyId,
      List<MetricTemplateInstance> result, Company company, String informationNotification,
      List<MetricValueDto> metricsValueFromTheLastInstance, List<String> fullTemplates,
      XSSFSheet sheet, int c, String templateFullPeriodIdentifier, String template,
      List<Integer> templateAndGroupPosition) throws DeliverableException {
    int begin;
    int end;
    TemplateInstance templateInstance = templateDataImportExtractorService.extractLastTemplateInstance(
        template);
    JSONObject templateSchemaJSON = new JSONObject(templateInstance.getRepresentation());
    Map<String, JSONObject> labelToJSONSchemaMap = templateDataImportExtractorService.extractLabelToJSONSchemaMap(
        templateSchemaJSON);
    List<String> labels = new ArrayList<>();
    for (String key : labelToJSONSchemaMap.keySet()) {
      if (labelToJSONSchemaMap.get(key).optBoolean("visible", false)) {
        labels.add(key);
      }
    }
    JSONObject submissionJSON = new JSONObject();
    TemplateData templateData = null;
    Period period = new Period();
    if (sheet.getRow(6).getCell(c) == null
        || sheet.getRow(6).getCell(c).getCellType() == Cell.CELL_TYPE_BLANK) {
      return informationNotification;
    }
    boolean existingtemplatedata = false;
    List<MetricTemplateInstance> existMetrics = metricTemplateInstanceRepository
        .findByCompanyIdAndPeriodIdentifierAndTemplateNameAndCategoryParamValue(companyId,
            templateFullPeriodIdentifier, template,
            templateInstance.getTemplate().getCategoryParam().getValue());
    if (existMetrics != null && existMetrics.size() == 1) {
      existingtemplatedata = true;
    } else if (existMetrics != null && existMetrics.size() > 1) {
      System.out.println("existMetrics.size()>1");
    }
    begin = fullTemplates.indexOf(template) + 8;
    end = fullTemplates.lastIndexOf(template) + 8;
    int metricRank = 0;
    boolean submissionExistWithAtLeastOneMetricsHaveValue = isSubmissionExistWithAtLeastOneMetricsHaveValue(
        existingtemplatedata, existMetrics);
    if (submissionExistWithAtLeastOneMetricsHaveValue) {
      informationNotification += metricNotificationService.getInformationNotification(file, existMetrics.get(0));
    } else {
      for (int r = begin; r <= end; r++) {
        if (!templateAndGroupPosition.contains(r)) {
          extractMetricsValueAndCreateMetricTemplateInstance(result, company,
              metricsValueFromTheLastInstance, sheet, c, end, templateFullPeriodIdentifier,
              templateInstance, labelToJSONSchemaMap, labels, submissionJSON, existingtemplatedata,
              existMetrics, metricRank, r);
          metricRank++;
        }
      }
    }
    return informationNotification;
  }

  private void extractMetricsValueAndCreateMetricTemplateInstance(
      List<MetricTemplateInstance> result, Company company,
      List<MetricValueDto> metricsValueFromTheLastInstance, XSSFSheet sheet, int c, int end,
      String templateFullPeriodIdentifier, TemplateInstance templateInstance,
      Map<String, JSONObject> labelToJSONSchemaMap, List<String> labels, JSONObject submissionJSON,
      boolean existingtemplatedata, List<MetricTemplateInstance> existMetrics, int metricRank,
      int r) throws DeliverableException {
    XSSFRow row = sheet.getRow(r);
    String label =
        "metric (" + metricRank + ")";//metricsValueFromTheLastInstance.get(r - 9).getLabel();
    if (label.indexOf("(") > 0) {
      label = label.substring(0, label.indexOf("(")).trim();
    }
    if (existingtemplatedata) {
      JSONObject schema = labelToJSONSchemaMap.get(labels.get(metricRank));
      try {
        if (templateDataImportConverterService.convertValue(row.getCell(c), schema) != null) {
          submissionJSON.put(schema.getString("key"),
              templateDataImportConverterService.convertValue(row.getCell(c), schema));
        }
      } catch (DeliverableIncorrectMetricValueException e) {
        e.setCoordinate(r + 8, c + 2, sheet.getSheetName(), label, templateFullPeriodIdentifier);
        throw e;
      }
      if (r == end) {
        updateTemplateInstence(templateInstance, submissionJSON, existMetrics);
      }
    } else {
      JSONObject schema = labelToJSONSchemaMap.get(labels.get(metricRank));
      try {
        System.out.println(c);
        System.out.println(r);
        submissionJSON.put(schema.getString("key"),
            templateDataImportConverterService.convertValue(row.getCell(c), schema));
      } catch (DeliverableIncorrectMetricValueException e) {
        e.setCoordinate(r + 8, c + 2, sheet.getSheetName(), label, templateFullPeriodIdentifier);
        throw e;
      }
      if (r == end) {
        MetricTemplateInstance metricTemplateInstance = createMetricTemplateInstance(company, sheet,
            c, templateFullPeriodIdentifier, templateInstance, submissionJSON);
        metricTemplateInstance.setDate(new Date());
        result.add(metricTemplateInstance);
      }
    }
  }

  private void setPeriodIdentifiersToExcelLikeTable(String category, Long companyId,
      Map<String, List<MetricValueDto>> metrics, XSSFSheet sheet) {
    List<String> existingIdentifiersInSheet = new ArrayList<>();
    for (int c = 2; c < sheet.getRow(6).getLastCellNum(); c++) {
      if (sheet.getRow(6).getCell(c) == null
          || sheet.getRow(6).getCell(c).getCellType() == Cell.CELL_TYPE_BLANK) {
        break;
      }
      String templateFullPeriodIdentifier;
      if (sheet.getRow(6).getCell(c).getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
        int numericValaue = (int) Math.round(sheet.getRow(6).getCell(c).getNumericCellValue());
        templateFullPeriodIdentifier = String.valueOf(numericValaue);
      } else {
        templateFullPeriodIdentifier = sheet.getRow(6).getCell(c).getStringCellValue();
      }
      existingIdentifiersInSheet.add(templateFullPeriodIdentifier);
    }

    List<String> listOfIdentifiersToAddToCompanyConfig = new ArrayList<>();
    for (String key : existingIdentifiersInSheet) {
      if (!metrics.keySet().contains(key)) {
        listOfIdentifiersToAddToCompanyConfig.add(key);
      }
    }
    for (String key : metrics.keySet()) {
      if (!existingIdentifiersInSheet.contains(key)) {
        MetricIdentifierDto identifierDto = new MetricIdentifierDto();
        identifierDto.setCategory(category);
        identifierDto.setIdentifier(key);
        identifierDto.setModeType(QuestAppTypeEnum.COMPANY);
        companyMetricService.hideSpreadsheetColumn(companyId, category, identifierDto);
      }
    }
    if (listOfIdentifiersToAddToCompanyConfig.size() != 0) {
      companyMetricsConfigurationService.saveMetricConfigurationIdentifiers(companyId, category,
          listOfIdentifiersToAddToCompanyConfig);
    }
  }

  @Override
  public MetricTemplateInstance createMetricTemplateInstance(Company company, XSSFSheet sheet,
      int c, String templateFullPeriodIdentifier, TemplateInstance templateInstance,
      JSONObject submissionJSON) throws DeliverableTokenIdentifierIsUndefinedException {
    TemplateData templateData;
    Period period;
    templateData = new TemplateData(submissionJSON.toString(), templateInstance);
    templateData.setSubmissionTime(new Date());
    templateData = templateDataRepository.save(templateData);
    try {
      period = this.templateDataImportConverterService.createPeriodFromIdentifier(
          templateFullPeriodIdentifier);
    } catch (DeliverableTokenIdentifierIsUndefinedException e) {
      e.setCoordinate(c, sheet.getSheetName(), templateFullPeriodIdentifier);
      logger.error("An error occurred", e);
      throw e;
    }
    MetricTemplateInstance metricTemplateInstance = new MetricTemplateInstance(templateData,
        period, templateInstance.getTemplate().getCategoryParam(), company);
    metricTemplateInstance.setTemplateInstance(templateInstance);
    return metricTemplateInstance;
  }

  private boolean isSubmissionExistWithAtLeastOneMetricsHaveValue(boolean existingtemplatedata,
      List<MetricTemplateInstance> existMetrics) {
    boolean submissionExistWithAtLeastOneMetricsHaveValue = false;
    if (existingtemplatedata && (existMetrics.get(0).getTemplateData().getSubmission() != null
        || existMetrics.get(0).getTemplateData().getSubmission() != "")) {
      //sendInformationNotification(file,user,existMetrics.get(0));
      JSONObject submission = new JSONObject(existMetrics.get(0).getTemplateData().getSubmission());
      List<String> keys = new ArrayList<>();
      submission.keys().forEachRemaining(key -> keys.add(key));
      for (String key : keys) {
        Object value = submission.get(key);
        System.out.println(value);
        if (key.contains("DECIMAL")) {
          JSONObject valueObj = (JSONObject) submission.get(key);
          if (!valueObj.get("_value").equals("null")) {
            submissionExistWithAtLeastOneMetricsHaveValue = true;
            break;
          }
        } else {
          if (!value.equals("null") && value != null) {
            System.out.println(value);
            submissionExistWithAtLeastOneMetricsHaveValue = true;
            break;
          }
        }
      }
    }
    return submissionExistWithAtLeastOneMetricsHaveValue;
  }

  private void updateTemplateInstence(TemplateInstance templateInstance, JSONObject submissionJSON,
      List<MetricTemplateInstance> existMetrics) {
    TemplateData templateData1 = templateDataRepository
        .findById(existMetrics.get(0).getTemplateData().getId()).get();
    templateData1.setSubmission(submissionJSON.toString());
    templateData1.setTemplateInstance(templateInstance);
    templateDataRepository.save(templateData1);
    MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository
        .findByTemplateDataId(templateData1.getId());
    metricTemplateInstance.setTemplateInstance(templateInstance);
    metricTemplateInstance.setDate(new Date());
    metricTemplateInstanceRepository.save(metricTemplateInstance);
  }

  @Override
  public Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues) {
    return metricValueService.findAllMetricsLabel(metricsValues, false);
  }

  @Override
  public List<MetricValueDto> findAllMetricsLabelFromLastInstance(
      List<List<MetricValueDto>> metricsValues) {
    return metricValueService.findAllMetricsLabelFromLastInstance(findAllMetricsLabel(metricsValues));
  }

  @Override
  public void importMetrics(File file, AIUser user, String category)
      throws IOException, CompanyNotFoundException,
      MultipleValuesFoundException, MandatoryFieldException, JSONException, DeliverableException, ParseException {
    FileInputStream fileInputStream = null;
    HSSFWorkbook workbook = null;
    List<MetricTemplateInstance> metrics = new ArrayList<MetricTemplateInstance>();
    try {
      fileInputStream = new FileInputStream(file);
      workbook = new HSSFWorkbook(fileInputStream);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
      HSSFSheet sheet = workbook.getSheetAt(i);
      if (!workbook.isSheetHidden(i) && !workbook.isSheetVeryHidden(i)) {
        metrics.addAll(generateMetricFromSheet(sheet, fileInputStream, user, category));
      }
    }
    metricTemplateInstanceRepository.saveAll(metrics);
    metricNotificationService.sendSuccessNotification(file, user, "Metrics Import");
  }

  private List<MetricTemplateInstance> generateMetricFromSheet(HSSFSheet sheet,
      FileInputStream fileInputStream,
      AIUser user, String category)
      throws IOException, CompanyNotFoundException, MultipleValuesFoundException,
      MandatoryFieldException, JSONException, DeliverableException, ParseException {
    List<MetricTemplateInstance> metrics = new ArrayList<>();
    metrics = setMetricPeriodValues(sheet, fileInputStream, user);
    for (int j = 0; j < metrics.size(); j++) {
      metrics.get(j).getPeriod().setIdentifier(metrics.get(j).getPeriod().generateIdentifier());
      TemplateInstance templateInstance = templateDataImportExtractorService.extractLastTemplateInstance(
          sheet.getSheetName());
      JSONObject templateSchemaJSON = new JSONObject(templateInstance.getRepresentation());
      metrics.get(j).setTemplateInstance(templateInstance);
      metrics.get(j).setTemplate(templateInstance.getTemplate());
      metrics.get(j).setCategoryParam(templateInstance.getTemplate().getCategoryParam());
      JSONObject submissionJSON = new JSONObject();
      Map<String, JSONObject> labelToJSONSchemaMap = templateDataImportExtractorService.extractLabelToJSONSchemaMap(
          templateSchemaJSON);
      Map<String, List<String>> metricLabelGroups = templateDataImportExtractorService.extractLabelGroups(
          templateSchemaJSON);
      for (int i = METRIC_GLOBAL_HEADERS_MAX_ROWS + 3; i <= sheet.getLastRowNum(); i++) {
        if (sheet.getRow(i) == null
            || sheet.getRow(i).getCell(0).getCellType() == Cell.CELL_TYPE_BLANK
            || sheet.getRow(i).getCell(0) == null) {
          break;
        }
        String metricName = sheet.getRow(i).getCell(0).getStringCellValue().trim();
        String group = metricLabelGroups.get(metricName).get(0);
        metricLabelGroups.get(metricName).remove(group);
        Cell cell = sheet.getRow(i).getCell(j + 1);
        JSONObject schema = labelToJSONSchemaMap.get(group + " " + metricName);
        submissionJSON.put(schema.getString("key"),
            templateDataImportConverterService.convertValue(cell, schema));
      }
      TemplateData templateData = new TemplateData(submissionJSON.toString(), templateInstance);
      templateData.setSubmissionTime(new Date());
      templateData = templateDataRepository.save(templateData);
      metrics.get(j).setTemplateData(templateData);
      /**
       * ADD ASSERTION : NO DUPLICATION EXIST : THRICE TEMPLATE-PERIOD-COMPANY
       */
      List<MetricTemplateInstance> existMetrics = metricTemplateInstanceRepository
          .findByCompanyIdAndPeriodIdentifierAndTemplateNameAndCategoryParamValue(
              metrics.get(j).getCompany().getId(), metrics.get(j).getPeriod().getIdentifier(),
              metrics.get(j).getTemplate().getName(),
              templateInstance.getTemplate().getCategoryParam().getValue());
      if (existMetrics != null && existMetrics.size() != 0) {
        String
            description =
            "Existing metrics, with Company : " + metrics.get(j).getCompany().getShortName()
                + " and identifier " + metrics.get(j).getPeriod().getIdentifier()
                + " with the template " + metrics.get(j).getTemplate().getName();
        metricNotificationService.sendErrorNotification(description, user);

        throw new RuntimeException(
            "metrics exist in the data base, please enter non existing metrics ");
      }

    }
    return metrics;
  }

  @Override
  public String constructSubmissionFomTemplate(Template template) {
    TemplateInstance templateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    JSONObject templateSchemaJSON = new JSONObject(templateInstance.getRepresentation());
    JSONObject submissionJSON = new JSONObject();
    Map<String, JSONObject> labelToJSONSchemaMap = templateDataImportExtractorService.extractLabelToJSONSchemaMap(
        templateSchemaJSON);
    Map<String, List<String>> metricLabelGroups = templateDataImportExtractorService.extractLabelGroups(
        templateSchemaJSON);
    List<MetricValueDto> metrics = metricUtilsService.extractMetricsByTemplate(template.getId());
    for (MetricValueDto metric : metrics) {
      String metricName = metric.getLabel();
      String group = metricLabelGroups.get(metricName).get(0);
      metricLabelGroups.get(metricName).remove(group);
      JSONObject schema = labelToJSONSchemaMap.get(group + " " + metricName);
      submissionJSON.put(schema.getString("key"),
          templateDataImportExtractorService.initValue(schema));
    }
    return submissionJSON.toString();
  }

  private List<MetricTemplateInstance> setMetricPeriodValues(HSSFSheet sheet,
      FileInputStream fileInputStream,
      AIUser user)
      throws IOException, MandatoryFieldException, CompanyNotFoundException, MultipleValuesFoundException {
    List<MetricTemplateInstance> metrics = new ArrayList<>();

    for (int j = 1; j <= sheet.getRow(0).getLastCellNum(); j++) {
      if (sheet.getRow(0).getCell(j) == null
          || sheet.getRow(0).getCell(j).getCellType() == Cell.CELL_TYPE_BLANK) {
        break;
      }
      MetricTemplateInstance metric = new MetricTemplateInstance();
      metric.setPeriod(new Period());
      boolean isDate = false;
      boolean isPeriod = false;
      for (int i = 0; i <= METRIC_GLOBAL_HEADERS_MAX_ROWS; i++) {
        String colName = sheet.getRow(i).getCell(0).getStringCellValue().trim();
        Cell cell = sheet.getRow(i).getCell(j);
        String cellValue = null;
        Double cellNumberValue = null;
        if (cell != null) {
          int cellType = sheet.getRow(i).getCell(j).getCellType();
          if (cellType != 0) {
            cellValue = sheet.getRow(i).getCell(j).getStringCellValue().trim();
          } else if (cellType == 0) {
            cellNumberValue = cell.getNumericCellValue();
          }
        } else {
          cellValue = "";
        }
        if (colName.equalsIgnoreCase("Company")) {
          setCompany(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("Date/Period")) {
          DatePeriodEnum periodType = setPeriodPeriodOrDate(fileInputStream, user, cellValue, i, metric);
          if (periodType.equals(DatePeriodEnum.DATE)) {
            isDate = true;
          }
          if (periodType.equals(DatePeriodEnum.PERIOD)) {
            isPeriod = true;
          }
        } else if (colName.equalsIgnoreCase("Scenario")) {
          setPeriodScenario(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("Period Value") && isDate) {
          setPeriodExactDate(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("Period Type") && isPeriod) {
          setPeriodPeriodType(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("M/Q/HY/Annual") && isPeriod) {
          setPeriodValue(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("Year Type") && (isPeriod || isDate)) {
          setPeriodYearType(fileInputStream, user, cellValue, i, metric);
        } else if (colName.equalsIgnoreCase("Year") && isPeriod) {
          setPeriodYear(fileInputStream, user, cellNumberValue, i, metric);
        }
      }
      metrics.add(metric);
    }
    return metrics;
  }

  public DatePeriodEnum setPeriodPeriodOrDate(FileInputStream fileInputStream, AIUser user, String cellValue, int i,
      MetricTemplateInstance metric) throws IOException, MandatoryFieldException {
    DatePeriodEnum periodType;
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Date or Period is required! (Ligne:" + i + " cell:1)", user);
      throw new MandatoryFieldException();
    } else {
      periodType = DatePeriodEnum.valueOf(
          cellValue.toUpperCase().replace(" ", "_"));
      metric.getPeriod().setPeriodOrDate(periodType);
    }
    return periodType;
  }

  public void setPeriodValue(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException {
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Period is required! (Ligne:" + i + " cell:1)", user);
      throw new MandatoryFieldException();
    } else {
      metric.getPeriod().setValue(cellValue);
    }
  }

  public void setPeriodYear(FileInputStream fileInputStream, AIUser user, Double cellNumberValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException {
    if (cellNumberValue == null || cellNumberValue.isNaN()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Year is required! (Ligne:" + i + " cell:1)", user);
      throw new MandatoryFieldException();
    } else {
      metric.getPeriod().setYear(cellNumberValue.intValue());
    }
  }

  public void setPeriodYearType(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException {
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Year type is required! (Ligne:" + i + "cell:1)", user);
      throw new MandatoryFieldException();
    } else {
      metric.getPeriod()
          .setYearType(YearTypeEnum.valueOf(cellValue.toUpperCase().replace(" ", "_")));
    }
  }

  public void setPeriodPeriodType(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException {
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Period type is required! (Ligne:" + i + "cell:1)", user);
      throw new MandatoryFieldException();
    } else {
      metric.getPeriod()
          .setPeriodType(PeriodTypeEnum.valueOf(cellValue.toUpperCase().replace(" ", "_")));
    }
  }

  public void setPeriodExactDate(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException {
    if (!cellValue.trim().isEmpty()) {
      DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      Date date = null;
      try {
        date = formater.parse(cellValue);
      } catch (ParseException e) {
        logger.error("An error occurred", e);
        metricNotificationService.sendErrorNotification("Period value must be a date! (Ligne:" + i + " cell:1)", user);
      }
      metric.getPeriod().setExactDate(date);
    } else {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Period value is required! (Ligne:" + i + "cell:1)", user);
      throw new MandatoryFieldException();
    }
  }

  public void setPeriodScenario(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException, CompanyNotFoundException, MultipleValuesFoundException {
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Scenario is required! (Ligne:" + i + " cell:1)", user);
      throw new MandatoryFieldException();
    }
    List<OrderedParameter> scenarios = orderedParameterRepository
        .findParameterByValueAndTypeAndActiveTrue(cellValue,
            ParameterTypeEnum.DELIVERABLE_SCENARIO);
    if (scenarios.isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Scenario not found! (Ligne:" + i + " cell:1)", user);
      throw new CompanyNotFoundException();
    } else if (scenarios.size() > 1) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Multiple scenario found! (Ligne:" + i + " cell:1)", user);
      throw new MultipleValuesFoundException();
    } else {
      metric.getPeriod().setScenario(scenarios.get(0));
    }
  }

  public void setCompany(FileInputStream fileInputStream, AIUser user, String cellValue, int i, MetricTemplateInstance metric)
      throws IOException, MandatoryFieldException, CompanyNotFoundException, MultipleValuesFoundException {
    if (cellValue.trim().isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Company is required! (Ligne:" + i + " cell:1)", user);
      throw new MandatoryFieldException();
    }
    List<Company> companies = companyRepository.findByShortName(cellValue);
    if (companies.isEmpty()) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Company not found in companies list! (Ligne:" + i + " cell:1)", user);
      throw new CompanyNotFoundException();
    } else if (companies.size() > 1) {
      fileInputStream.close();
      metricNotificationService.sendErrorNotification("Multiple companies found! (Ligne:" + i + " cell:1)", user);
      throw new MultipleValuesFoundException();
    } else {
      metric.setCompany(companies.get(0));
    }
  }

  @Override
  public List<String> extractNamesFromMap(Map<String, List<String>> labelTemplateList) {
    List<String> result = new ArrayList<>();
    int k = 7;
    String lastTemplate = "";
    String lastGroup = "";
    for (Entry<String, List<String>> entry : labelTemplateList.entrySet()) {
      if (k == 7) {
        lastTemplate = entry.getValue().get(0);
      }
      if (k != 7) {
        if (!entry.getValue().get(0).equals(lastTemplate)) {
          lastTemplate = entry.getValue().get(0);
          result.add("line to step over");
          k++;
        }
      }
      result.add(lastTemplate);

      k++;
    }//
    return result;

  }

  @Override
  public List<Integer> extractGroupPositionsFromLabelList(List<String> fullTemplatesAndGroups) {
    List<Integer> result = new ArrayList<>();
    for (int i = 0; i < fullTemplatesAndGroups.size() - 1; i++) {
      if (fullTemplatesAndGroups.get(i).equalsIgnoreCase("line to step over")) {
        result.add(i + 8);
      }
    }
    return result;
  }


}
