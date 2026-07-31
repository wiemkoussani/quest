package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CrossFormulaValueNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.DeliverablePeriodTaskInstanceRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceReviewRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.service.Deliverables.*;
import com.africinvest.utils.ExpressionParser;
import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MetricValueServiceImpl implements IMetricValueService {

  private static final String SUMMARY_FIELD = "visible";

  private final IMetricUtilsService utils;

  private final ICompanyMetricUtilsService companyMetricUtilsService;

  private final IMetricValueUtilsService metricValueUtilsService;


  private final TemplateDataRepository templateDataRepository;

  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;

  private final IMetricExchangeRateService metricExchangeRateService;

  private final ICompanyMetricTemplateInstanceService companyMetricTemplateInstanceService;

  private final ITemplateCrossFormulaService templateCrossFormulaService;

  private final MetricTemplateInstanceReviewRepository reviewRepository;

  private final DeliverablePeriodTaskInstanceRepository deliverablePeriodTaskInstanceRepository;

  private final IAiInsightsService aiInsightsService;

  private final IMetricTemplateInstanceService metricTemplateInstanceService;
  private final CompanyRepository companyRepository;


  @Override
  @Transactional
  public MetricValueDto recalculateFormula(MetricValueDto metricDto) {
    metricDto.setMutated(false);
    setFormulaUnmutated(metricDto);
    return metricDto;
  }

  @Override
  @Transactional
  public Map<String, Long> saveMultipleMetricValue(List<MetricValueDto> metricDtoList, DealMetricInfoDto dealMetricInfoDto) {
    Map<String, Long> result = new HashMap<>(); // identifierToTemplateDataId
    metricDtoList.forEach(metricValueDto -> {
      if (result.get(metricValueDto.getIdentifier()) != null) {
        if (metricValueDto.getTemplateDataId() == null) {
          metricValueDto.setTemplateDataId(result.get(metricValueDto.getIdentifier()));
        }
      }
      Long templateDataId = this.saveMetricValue(metricValueDto, dealMetricInfoDto);
      result.put(metricValueDto.getIdentifier(), templateDataId);
    });
    return result;
  }

  @Override
  @Transactional
  public Long saveMetricValue(MetricValueDto metricValueDto, DealMetricInfoDto dealMetricInfoDto) {
    TemplateData templateData = this.getTemplateData(metricValueDto);
    JSONObject submission = new JSONObject(templateData.getSubmission());
    boolean isDecimal = metricValueDto.getFormat().equals(MetricReportingFormatEnum.DECIMAL);
    if (!isDecimal) {
      submission.put(metricValueDto.getKey(), metricValueDto.getValue());
    } else {

      String originalValue = null;

      if (submission.has(metricValueDto.getKey())) {
        JSONObject obj = submission.getJSONObject(metricValueDto.getKey());
        if (!obj.isNull("_value")) {
          Object value = obj.opt("_value");
          originalValue = value != null ? value.toString() : null;
        }
      }

      String value = metricExchangeRateService.getConvertedMetricValue(metricValueDto.getValue(), originalValue,
          metricValueDto.getMetricTemplateInstanceId(), metricValueDto.getIdentifier(), dealMetricInfoDto, metricValueDto.isWithUnit());
      if (sameValue(metricValueDto, submission) && (dealMetricInfoDto != null && !dealMetricInfoDto.getIsFCY())) {
        return templateData.getId();
      }
      if (metricValueDto.isHasFormula()) {
        if (metricValueDto.isMutable()) {
          if (submission.has(metricValueDto.getKey())) {
            JSONObject decimalObj = submission.getJSONObject(metricValueDto.getKey());
            decimalObj.put("_value", value);
            decimalObj.put("_mutated", true);
          } else {
            JSONObject decimalObj = new JSONObject();
            decimalObj.put("_value", value);
            decimalObj.put("_mutated", true);
            submission.put(metricValueDto.getKey(), decimalObj);
          }
        }
      } else {
        if (submission.has(metricValueDto.getKey())) {
          JSONObject decimalObj = submission.getJSONObject(metricValueDto.getKey());
          decimalObj.put("_value", value);
        } else {
          JSONObject decimalObj = new JSONObject();
          decimalObj.put("_value", value);
          submission.put(metricValueDto.getKey(), decimalObj);
        }
      }
    }
    templateData.setSubmission(submission.toString());
    templateDataRepository.save(templateData);

    Company company = null;
    if (metricValueDto.getCompanyId() != null) {
      company = companyRepository.findById(metricValueDto.getCompanyId()).orElse(null);
    }
    if (company != null) {
      List<Deal> deals = company.getDeals();
      deals.forEach(deal -> {
        aiInsightsService.updateLastEntityUpdateByEntityIdAndEntityType(deal.getId(), AiInsightEntityTypeEnum.DEAL);
      });
    }
    aiInsightsService.updateLastEntityUpdateByEntityIdAndEntityType(metricValueDto.getCompanyId(), AiInsightEntityTypeEnum.METRIC);
    return templateData.getId();
  }

  private TemplateData getTemplateData(MetricValueDto metricDto) {
    TemplateData templateData;
    boolean isFirstSubmission = metricDto.getTemplateDataId() == null;
    if (isFirstSubmission) {
      MetricTemplateInstanceDto metricTemplateInstanceDto = companyMetricTemplateInstanceService.createMetricTemplateInstanceForFirstSubmission(
          metricDto, null);
      MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findById(metricTemplateInstanceDto.getId())
          .orElse(null);
      templateData = metricTemplateInstance.getTemplateData();
    } else {
      templateData = templateDataRepository.findById(metricDto.getTemplateDataId()).orElse(null);
    }
    return templateData;
  }

  @Override
  public void saveMetricUnit(MetricValueDto metricValueDto) {
    TemplateData templateData = templateDataRepository.findById(metricValueDto.getTemplateDataId()).orElse(null);
    JSONObject submission = new JSONObject(templateData.getSubmission());
    JSONObject decimalObj = submission.getJSONObject(metricValueDto.getKey());
    JSONObject unit = new JSONObject(metricValueDto.getUnit());
    decimalObj.put("_unit", unit);
    templateData.setSubmission(submission.toString());
    templateDataRepository.save(templateData);

  }

  @Override
  @Transactional
  public MetricValueDto updateMetricFormulaValue(MetricValueDto metricDto) {
    TemplateData data = templateDataRepository.findById(metricDto.getTemplateDataId()).orElseThrow();
    JSONObject submission = new JSONObject("{}");
    if (data.getSubmission() != null) {
      submission = new JSONObject(data.getSubmission());
    }
    JSONObject value = new JSONObject();
    value.put("_value", metricDto.getValue() == null ? "null" : metricDto.getValue());
    value.put("_mutated", metricDto.isMutated());
    submission.put(metricDto.getKey(), value);
    JSONObject decimalObj = submission.optJSONObject(metricDto.getKey());
    if (decimalObj != null && decimalObj.has("_mutated") && decimalObj.getBoolean("_mutated")) {
      metricDto.setMutated(true);
      return metricDto;
    }
    JSONObject schema = new JSONObject(data.getTemplateInstance().getRepresentation());
    String evaluableExpression = getEvaluableExpression(schema, metricDto, data, submission);
    if (evaluableExpression == null) {
      return metricValueUtilsService.persistFormulaValueNull(metricDto, data, submission);
    }
    evaluableExpression = evaluableExpression.replace(",", ".");
    double calculatedValue = ExpressionParser.eval(evaluableExpression);
    return metricValueUtilsService.persistNewFormulaValue(metricDto, data, submission, calculatedValue);
  }

  private void setFormulaUnmutated(MetricValueDto metricDto) {
    TemplateData data = templateDataRepository.findById(metricDto.getTemplateDataId()).orElse(null);
    TemplateInstance instance = data.getTemplateInstance();
    JSONObject submission = new JSONObject(data.getSubmission());
    metricDto.setMutated(false);
    JSONObject schema = new JSONObject(instance.getRepresentation());
    String evaluableExpression = getEvaluableExpression(schema, metricDto, data, submission);
    if (evaluableExpression == null) {
      metricValueUtilsService.persistFormulaValueNull(metricDto, data, submission);
      return;
    }
    evaluableExpression = evaluableExpression.replace(",", ".");
    double calculatedValue = ExpressionParser.eval(evaluableExpression);
    metricValueUtilsService.persistNewFormulaValue(metricDto, data, submission, calculatedValue);
  }

  @Override
  public void updateFormula(Map<String, List<MetricValueDto>> map) {
    updateFormulaMetricValues(map);
    updateFormulaMetricValues(map);
  }

  private void updateFormulaMetricValues(Map<String, List<MetricValueDto>> map) {
    map.forEach((key, metricList) -> {
      metricList.stream().filter(MetricValueDto::isHasFormula).forEach(this::updateMetricFormulaValue);
    });
  }

  public void updateFormulaReviewsMap(Map<Long, Map<String, List<MetricValueDto>>> outerMap) {
    outerMap.forEach((reviewId, innerMap) -> {
      updateFormulaMetricValues(innerMap);
    });
    outerMap.forEach((reviewId, innerMap) -> {
      updateFormulaMetricValues(innerMap);
    });
  }

  @Override
  @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
  public String calculateMetricsWithoutPersist(Long companyId, String category, String template, Long templateInstanceId,
      SubmissionAtPeriodDto submissionAtPeriodDto) {
    String result;

    MetricValueDto metricDto = new MetricValueDto();
    metricDto.setCompanyId(companyId);
    metricDto.setTemplate(template);
    metricDto.setCategory(category);
    metricDto.setIdentifier(submissionAtPeriodDto.getPeriod().getIdentifier());

    MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findById(templateInstanceId)
        .orElse(null);

    if (submissionAtPeriodDto.getSubmission() != null) {
      metricTemplateInstance.getTemplateData().setSubmission(submissionAtPeriodDto.getSubmission());
      if (metricTemplateInstance.getReviews().size() > 0) {
        metricTemplateInstance.getLastReview().getTemplateData().setSubmission(submissionAtPeriodDto.getSubmission());
      }
    }
    metricTemplateInstance.setPeriod(submissionAtPeriodDto.getPeriod());
    List<MetricTemplateInstance> metricTemplateInstanceList = new ArrayList<>();
    metricTemplateInstanceList.add(metricTemplateInstance);
    Map<String, List<MetricValueDto>> identifierToAllMetrics = companyMetricUtilsService.generateCompanyRelatedMetricsMap(
        metricTemplateInstanceList, true,
        SUMMARY_FIELD, QuestAppTypeEnum.ERP, submissionAtPeriodDto.getConsultationDate(), null);
    this.updateFormula(identifierToAllMetrics);
    JSONObject submissionResult = new JSONObject();
    for (Map.Entry<String, List<MetricValueDto>> entry : identifierToAllMetrics.entrySet()) {
      for (MetricValueDto metricValueDto : entry.getValue()) {
        JSONObject value = new JSONObject();
        value.put("_value", metricValueDto.getValue());
        value.put("_mutated", metricValueDto.isMutated());
        submissionResult.put(metricValueDto.getKey(), value);
      }
    }
    result = submissionResult.toString();
    return result;
  }


  private boolean sameValue(MetricValueDto metricDto, JSONObject submission) {
    if (submission.has(metricDto.getKey())) {
      try {
        JSONObject originalValue = submission.getJSONObject(metricDto.getKey());
        DecimalFormat decimalFormat = new DecimalFormat("0.00000000");
        return decimalFormat.format(Double.parseDouble(originalValue.getString("_value")))
            .equals(decimalFormat.format(Double.parseDouble(metricDto.getValue())));
      } catch (Exception ex) {
        return false;
      }
    }
    return false;
  }

  @Override
  public Map<Long, Map<String, List<MetricValueDto>>> getReviewsExcelLike(Long metricTemplateInstanceId) {
    Map<Long, Map<String, List<MetricValueDto>>> map = utils.generateReviewsMap(metricTemplateInstanceId, false, SUMMARY_FIELD);
    updateFormulaReviewsMap(map);
    return map;
  }

  public String getEvaluableExpression(JSONObject schema, MetricValueDto metricDto, TemplateData data, JSONObject submission) {
    String formulaExpression = null;
    for (int i = 0; i < schema.getJSONArray("components").length(); i++) {
      JSONArray fieldsetComponents = schema.getJSONArray("components").getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < fieldsetComponents.length(); j++) {
        JSONObject component = fieldsetComponents.getJSONObject(j);
        if (component.get("key").equals(metricDto.getKey())) {
          formulaExpression = component.getJSONObject("properties").getJSONObject("formula").getString("formulaExpression");
          JSONArray formulaMembers = component.getJSONObject("properties").getJSONObject("formula").getJSONArray("formulaMembers");
          JSONArray formulaMembersSorted = sortDescByLabelLength(formulaMembers);
          try {
            formulaExpression = this.calculateCrossFormulaValues(formulaExpression, data, metricDto);
          } catch (CrossFormulaValueNotFoundException e) {
            return null;
          }
          formulaExpression = this.replaceAllLabelsWithKeys(formulaExpression, formulaMembersSorted);
        }
      }
    }
    for (String key : metricDto.getFormulaMembersKeys()) {
      boolean notCrossFormula = !key.contains("$CrossFormula(");
      if (notCrossFormula) {
        boolean hasValue =
            !submission.isNull(key) && !submission.getJSONObject(key).isNull("_value") && !submission.getJSONObject(key).get("_value")
                .toString().equalsIgnoreCase("null");
        if (!hasValue) {
          return null;
        }
        String operandValue;
        try {
          operandValue = submission.getJSONObject(key).getBigDecimal("_value").toPlainString();
        } catch (JSONException ex) {
          return null;
        }
        if (formulaExpression != null) {
          formulaExpression = formulaExpression.replaceAll(key, operandValue);
        }
      }
    }
    return formulaExpression;
  }

  public String calculateCrossFormulaValues(String formula, TemplateData templateData, MetricValueDto metricDto)
      throws CrossFormulaValueNotFoundException {
    String identifier;
    Period period;
    while (formula.contains("$CrossFormula(")) {
      identifier = formula.substring(formula.indexOf("$CrossFormula("), formula.indexOf(")", formula.indexOf("$CrossFormula(")) + 1);
      MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findByTemplateDataId(templateData.getId());
      if (metricTemplateInstance == null && metricDto.getMetricTemplateInstanceId() != null) {
        metricTemplateInstance = metricTemplateInstanceRepository.findById(metricDto.getMetricTemplateInstanceId()).orElse(null);
      }
      Long companyId;
      Date templateDataDate = new Date();
      if (metricTemplateInstance == null) {
        MetricTemplateInstanceReview review = reviewRepository.findByTemplateDataId(templateData.getId());
        if (review != null) {
          companyId = review.getMetricTemplateInstance().getCompany().getId();
          templateDataDate = review.getDate();

          period = review.getMetricTemplateInstance().getPeriod();
        } else {
          DeliverablePeriodTaskInstance deliverablePeriodTaskInstance = deliverablePeriodTaskInstanceRepository.findByTemplateDataId(
              templateData.getId());
          period = deliverablePeriodTaskInstance.getPeriodIdentifier().getScenarioPeriod();
          companyId = deliverablePeriodTaskInstance.getTaskInstance().getCompanyValidator().getId();
        }
      } else {
        period = metricTemplateInstance.getPeriod();
        companyId = metricTemplateInstance.getCompany().getId();

      }
      CrossFormulaValueReqDto reqDto = new CrossFormulaValueReqDto(
          identifier.substring(identifier.indexOf("$CrossFormula(") + "$CrossFormula(".length(), identifier.indexOf(")")), companyId,
          templateDataDate);

      reqDto.setPeriod(period);
      CrossFormulaValueDto crossFormulaValueDto = templateCrossFormulaService.getCrossFormulaValueByIdentifier(reqDto);
      metricDto.getCrossFormulaDependenciesInfo().add(crossFormulaValueDto.getDetails());
      Double value = crossFormulaValueDto.getValue();
      if (value == null) {
        throw new CrossFormulaValueNotFoundException(identifier);
      }
      DecimalFormat decimalFormat = new DecimalFormat("0.0000000000");
      formula = formula.replaceAll(Pattern.quote(identifier), decimalFormat.format(value));
    }
    return formula;
  }

  private String replaceAllLabelsWithKeys(String formulaExpression, JSONArray formulaMembersSorted) {
    for (int k = 0; k < formulaMembersSorted.length(); k++) {
      boolean notCrossFormula = !formulaMembersSorted.getJSONObject(k).getString("key").contains("$CrossFormula(");
      if (notCrossFormula) {
        formulaExpression = replaceLabelByKey(formulaExpression, formulaMembersSorted.getJSONObject(k));
      }
    }
    return formulaExpression;
  }

  private String replaceLabelByKey(String formulaExpression, JSONObject member) {
    return formulaExpression.replaceAll(Pattern.quote(member.getString("label")), member.getString("key"));
  }


  public JSONArray sortDescByLabelLength(JSONArray members) {
    JSONArray result = new JSONArray();
    List<JSONObject> jsonList = new ArrayList<>();
    for (int i = 0; i < members.length(); i++) {
      jsonList.add(members.getJSONObject(i));
    }
    jsonList.sort(new Comparator<JSONObject>() {
      private static final String KEY_NAME = "label";

      @Override
      public int compare(JSONObject a, JSONObject b) {
        if (!a.has(KEY_NAME) || !b.has(KEY_NAME)) {
          return b.getString("key").length() - a.getString("key").length();
        }
        return b.getString(KEY_NAME).length() - a.getString(KEY_NAME).length();
      }
    });

    for (int i = 0; i < members.length(); i++) {
      result.put(jsonList.get(i));
    }
    return result;
  }

  @Override
  public Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues, boolean export) {
    String s = export ? "#" : "";
    Map<String, List<String>> labelTemplateList = new LinkedHashMap<>();
    for (List<MetricValueDto> dtoList : metricsValues) {
      for (MetricValueDto dto : dtoList) {
        List<String> templatesAndGroup = new ArrayList<>();
        String newLabel = null;
        if (!labelTemplateList.keySet().contains(dto.getLabel())) {
          newLabel = dto.getLabel();
        } else {
          String labelGV = dto.getLabel() + " (" + s + dto.getTemplate() + s + ")";
          if (labelTemplateList.get(labelGV) != null
              && labelTemplateList.get(labelGV).contains(dto.getTemplate())
              && !labelTemplateList.get(labelGV).contains(dto.getGroup())) {
            newLabel =
                dto.getLabel() + " (" + s + dto.getTemplate() + " " + dto.getGroup() + s + ")";
          } else if (!labelTemplateList.get(dto.getLabel()).contains(dto.getTemplate())) {

            newLabel = labelGV;
          } else {
            if (!labelTemplateList.get(dto.getLabel()).contains(dto.getGroup())) {
              newLabel =
                  dto.getLabel() + " (" + s + dto.getTemplate() + " " + dto.getGroup() + s + ")";
            }
          }
        }
        if (newLabel != null) {
          templatesAndGroup.add(dto.getTemplate());
          templatesAndGroup.add(dto.getGroup());
          labelTemplateList.put(newLabel, templatesAndGroup);
        }
      }
    }
    return labelTemplateList;
  }

  @Override
  public List<MetricValueDto> findAllMetricsLabelFromLastInstance(
      Map<String, List<String>> labelTemplateList) {
    List<List<String>> templateList = new ArrayList<>(labelTemplateList.values());
    List<String> templates = new ArrayList<>();
    for (List<String> temps : templateList) {
      if (!templates.contains(temps.get(0))) {
        templates.add(temps.get(0));
      }
    }
    List<MetricValueDto> metrics = new ArrayList<>();
    for (String name : templates) {
      metrics.addAll(metricTemplateInstanceService.extractVisibleMetricsByTemplate(name));
    }

    return metrics;
  }


}