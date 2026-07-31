package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.DeliverableException;
import com.africinvest.erp.exception.DeliverableIncorrectMetricValueException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceReviewRepository;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.IMetricTemplateInstanceReviewService;
import com.africinvest.erp.service.importExcel.*;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.apache.commons.io.IOUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class MetricTemplateInstanceReviewDataImportServiceImpl implements IMetricTemplateInstanceReviewDataImportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyRepository companyRepository;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  @Lazy
  private final IDealMetricsService dealMetricsService;
  @Lazy
  private final ITemplateDataImportConverterService templateDataImportConverterService;
  private final ITemplateDataImportExtractorService templateDataImportExtractorService;
  private final IMetricNotificationService metricNotificationService;
  private final IMetricTemplateInstanceDataImportService metricTemplateInstanceDataImportService;
  private final IMetricTemplateInstanceReviewService metricTemplateInstanceReviewServiceImpl;
  private final MetricTemplateInstanceReviewRepository reviewRepository;


  @Transactional
  @Override
  public void importMetricTemplateInstanceReviews(File file, AIUser user, String category,
      Long companyId, MetricFilterDto filter) {
    FileInputStream fileInputStream = null;
    try {
      fileInputStream = new FileInputStream(file);
      String information = sheetsToMetricTemplateInstancesReviewsList(file, user,
          fileInputStream, category, companyId, filter);
      if (information != null && information != "") {
        metricNotificationService.sendSuccessNotification(file, user, "Metrics Reviews Import", information);
      } else {
        metricNotificationService.sendSuccessNotification(file, user, "Metrics Reviews Import");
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

  private String sheetsToMetricTemplateInstancesReviewsList(File file, AIUser user,
      FileInputStream fileInputStream, String category, Long companyId, MetricFilterDto filter)
      throws IOException, DeliverableException, ResultNotFoundException, NotUniqueResultException {

    XSSFWorkbook workbook = new XSSFWorkbook(fileInputStream);
    Company company = companyRepository.findById(companyId).orElse(null);
    DealMetrics dealMetrics = dealMetricsService.getMetricsByCompany(companyId, category,
        filter, QuestAppTypeEnum.ERP);
    String informationNotification = "";
    Map<String, List<MetricValueDto>> metrics = dealMetrics.getExcelLikeData();
    metricNotificationService.sendNoMetricsNotification(user, metrics);
    List<List<MetricValueDto>> metricsValues = new ArrayList<>(metrics.values());
    List<MetricValueDto> metricsValueFromTheLastInstance = metricTemplateInstanceDataImportService.findAllMetricsLabelFromLastInstance(
        metricsValues);
    Map<String, List<String>> metricLabelToTemplateGroupLabels = metricTemplateInstanceDataImportService.findAllMetricsLabel(metricsValues);
    List<String> templateLabelListFromTheLastInstance = extractTemplateLabelsFromMetricsOfLastInstance(
        metricsValueFromTheLastInstance);
    List<String> templateGroupLabels = metricTemplateInstanceDataImportService.extractNamesFromMap(metricLabelToTemplateGroupLabels);
    List<Integer> groupPositions = metricTemplateInstanceDataImportService.extractGroupPositionsFromLabelList(templateGroupLabels);
    List<MetricTemplateInstanceReview> reviews = new ArrayList<>();
    for (int nbSheet = 0; nbSheet < workbook.getNumberOfSheets(); nbSheet++) {
      XSSFSheet sheet = workbook.getSheetAt(nbSheet);
      String sheetName = sheet.getSheetName();
      Date date = null;
      SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
      try {
        date = formatter.parse(sheetName);
      } catch (ParseException e) {
        logger.error("An error occurred", e);
      }
      List<MetricTemplateInstance> result = new ArrayList<>();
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
        for (String template : templateLabelListFromTheLastInstance) {
          informationNotification = iterateEnteredTemplateReview(file, companyId, result, company,
              informationNotification, metricsValueFromTheLastInstance, templateGroupLabels, sheet,
              c, templateFullPeriodIdentifier, template, groupPositions);
        }
      }
      for (MetricTemplateInstance metricTemplateInstance : result) {
        MetricTemplateInstanceReviewDto reviewDto = new MetricTemplateInstanceReviewDto();
        reviewDto.setDate(date);
        if (sheet.getRow(2) != null && sheet.getRow(2).getCell(0) != null) {
          reviewDto.setDescription(sheet.getRow(2).getCell(0).getStringCellValue());
        }
        reviews.add(
            metricTemplateInstanceReviewServiceImpl.addReviewFromSheet(metricTemplateInstance,
                reviewDto));
      }
    }
    reviewRepository.saveAll(reviews);
    return informationNotification;
  }

  private String iterateEnteredTemplateReview(File file, Long companyId,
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
      return informationNotification;
    } else {
      //informationNotification += getInformationNotificationReview(file, existMetrics.get(0));
      return informationNotification;
    }
    begin = fullTemplates.indexOf(template) + 8;
    end = fullTemplates.lastIndexOf(template) + 8;
    int metricRank = 0;
    for (int r = begin; r <= end; r++) {
      if (!templateAndGroupPosition.contains(r)) {
        extractMetricsValueAndCreateMetricTemplateInstanceForMetricsReview(result, company,
            metricsValueFromTheLastInstance, sheet, c, end, templateFullPeriodIdentifier,
            templateInstance, labelToJSONSchemaMap, labels, submissionJSON, existingtemplatedata,
            existMetrics, metricRank, r);
        metricRank++;
      }
    }
    return informationNotification;
  }

  private List<String> extractTemplateLabelsFromMetricsOfLastInstance(
      List<MetricValueDto> metricsValueFromTheLastInstance) {
    List<String> result = new ArrayList<>();
    for (MetricValueDto metric : metricsValueFromTheLastInstance) {
      if (!result.contains(metric.getTemplate())) {
        result.add(metric.getTemplate());
      }
    }
    return result;
  }

  private void extractMetricsValueAndCreateMetricTemplateInstanceForMetricsReview(
      List<MetricTemplateInstance> result, Company company,
      List<MetricValueDto> metricsValueFromTheLastInstance, XSSFSheet sheet, int c, int end,
      String templateFullPeriodIdentifier, TemplateInstance templateInstance,
      Map<String, JSONObject> labelToJSONSchemaMap, List<String> labels, JSONObject submissionJSON,
      boolean existingtemplatedata, List<MetricTemplateInstance> existMetrics, int metricRank,
      int r) throws DeliverableException {
    XSSFRow row = sheet.getRow(r);
    String label = labels.get(metricRank);// metricsValueFromTheLastInstance.get(r - 9).getLabel();
    if (label.indexOf("(") > 0) {
      label = label.substring(0, label.indexOf("(")).trim();
    }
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
      MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceDataImportService.createMetricTemplateInstance(company, sheet,
          c, templateFullPeriodIdentifier, templateInstance, submissionJSON);
      metricTemplateInstance.setId(existMetrics.get(0).getId());
      result.add(metricTemplateInstance);
    }
  }


}
