package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.deliverable.Metric;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.MetricForexRateInfoDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.repository.deliverable.MetricRepository;
import com.africinvest.erp.repository.deliverable.TemplateDataRepository;
import com.africinvest.erp.service.Deliverables.IMetricExchangeRateService;
import com.africinvest.erp.service.Deliverables.IMetricValueUtilsService;
import java.math.BigDecimal;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MetricValueUtilsServiceImpl implements IMetricValueUtilsService {

  private final TemplateDataRepository templateDataRepository;
  private final IMetricExchangeRateService metricExchangeRateService;
  private final MetricRepository metricRepository;

  @Override
  public MetricValueDto createMetricValue(String templateName, JSONArray components, int i,
      JSONArray fieldsetComponents, int j) {
    MetricValueDto metric = new MetricValueDto(
        fieldsetComponents.getJSONObject(j).getString("label"), null,
        fieldsetComponents.getJSONObject(j).getString("key"),
        MetricReportingFormatEnum.valueOf(fieldsetComponents.getJSONObject(j).getString("type")));
    metric.setTemplate(templateName);
    metric.setGroup(components.getJSONObject(i).getString("label"));
    if (MetricReportingFormatEnum.valueOf(fieldsetComponents.getJSONObject(j).getString("type"))
        .equals(MetricReportingFormatEnum.SELECTION)) {
      JSONArray options = fieldsetComponents.getJSONObject(j).getJSONObject("properties")
          .getJSONArray("suggestions");
      for (int k = 0; k < options.length(); k++) {
        metric.getSuggestions().add(options.getString(k));
      }
    }
    if (fieldsetComponents.getJSONObject(j) != null && fieldsetComponents.getJSONObject(j).has("properties")
        && fieldsetComponents.getJSONObject(j).getJSONObject("properties") != null
        && fieldsetComponents.getJSONObject(j).getJSONObject("properties").has("hasFormula")) {
      Boolean hasFormula = fieldsetComponents.getJSONObject(j).getJSONObject("properties")
          .getBoolean("hasFormula");
      if (hasFormula) {
        metric.setHasFormula(hasFormula);
      }
    }

    return metric;
  }

  @Override
  public MetricValueDto persistNewFormulaValue(MetricValueDto metricDto, TemplateData data,
      JSONObject submission,
      double calculatedValue) {
    JSONObject decimalObj;
    if (metricExistInSubmission(metricDto, submission)) {
      decimalObj = submission.getJSONObject(metricDto.getKey());
    } else {
      decimalObj = new JSONObject();
    }

    decimalObj.put("_mutated", metricDto.isMutated());
    if (!metricDto.isMutated()) {
      if ((calculatedValue % 1) == 0) {
        decimalObj.put("_value", Integer.toString((int) calculatedValue));
        metricDto.setValue(Integer.toString((int) calculatedValue));
      } else {
        String value;
        try {
          value = BigDecimal.valueOf(calculatedValue).toPlainString();
        } catch (NumberFormatException e) {
          value = Double.toString(calculatedValue);
        }
        decimalObj.put("_value", value);
        metricDto.setValue(value);
      }
    }
    data.setSubmission(submission.toString());
    templateDataRepository.save(data);
    return metricDto;
  }

  @Override
  public MetricValueDto persistFormulaValueNull(MetricValueDto metricDto, TemplateData data,
      JSONObject submission) {
    if (metricExistInSubmission(metricDto, submission)) {
      submission.getJSONObject(metricDto.getKey()).put("_value", "null");
      submission.getJSONObject(metricDto.getKey()).put("_mutated", metricDto.isMutated());
    } else {
      submission.put(metricDto.getKey(), new JSONObject().put("_value", "null"));
    }
    metricDto.setValue(null);
    data.setSubmission(submission.toString());
    templateDataRepository.save(data);
    return metricDto;
  }

  //Extract Data from Metric
  @Override
  public MetricValueDto extractMetric(JSONObject submission, JSONObject component,
      Map<String, String> labelByKey,
      boolean adaptable, MetricForexRateInfoDto forexRateInfo) {
    MetricValueDto metric;
    boolean existInSubmission = submission.optJSONObject(component.getString("key")) != null;
    //Attribue Value
    String value = null;
    if (existInSubmission) {
      boolean hasValue = !submission.getJSONObject(component.getString("key")).isNull("_value")
          && !submission.getJSONObject(component.getString("key")).get("_value").toString().equalsIgnoreCase("null")
          && !submission.getJSONObject(component.getString("key")).get("_value").toString().equalsIgnoreCase("NaN")
          && !submission.getJSONObject(component.getString("key")).get("_value").toString().equalsIgnoreCase("")
          && !submission.getJSONObject(component.getString("key")).get("_value").toString().equalsIgnoreCase("Infinity");
      // The value is set here
      if (hasValue) {
        try {
          value = String.valueOf(submission.getJSONObject(component.getString("key")).getBigDecimal("_value"));
        } catch (JSONException ex) {
          value = null;
        }
      }
      metric = new MetricValueDto(
          (adaptable) ? labelByKey.get(component.getString("key")) : component.getString("label"),
          value,
          component.getString("key"),
          MetricReportingFormatEnum.valueOf(component.getString("type")));

      if (submission.getJSONObject(component.getString("key")).has("_mutated")) {
        boolean isMutated = submission.getJSONObject(component.getString("key"))
            .getBoolean("_mutated");
        metric.setMutated(isMutated);
      }
    } else {
      value = (!submission.isNull(component.getString("key"))) ? submission.getString(
          component.getString("key")) : null;
      metric = new MetricValueDto(
          (adaptable) ? labelByKey.get(component.getString("key")) : component.getString("label"),
          value,
          component.getString("key"),
          MetricReportingFormatEnum.valueOf(component.getString("type")));
    }
    metric.setPercentage(component.has("isPercentage") && component.getBoolean("isPercentage"));
    if (component.has("data")) {
      Metric metDef = metricRepository.findById(component.getJSONObject("data").getLong("id"))
          .orElse(null);
      metric.setDefinitions(metDef.getDefinitions());
    }
    metric.setRequired(component.has("required") && component.getBoolean("required"));
    if (MetricReportingFormatEnum.valueOf(component.getString("type")).equals(MetricReportingFormatEnum.SELECTION)) {
      JSONArray options = component.getJSONObject("properties").getJSONArray("suggestions");
      for (int k = 0; k < options.length(); k++) {
        metric.getSuggestions().add(options.getString(k));
      }
    }
    if (MetricReportingFormatEnum.valueOf(component.getString("type")).equals(MetricReportingFormatEnum.DECIMAL)) {
      updateDecimalMetric(submission, component, forexRateInfo, metric, value);

    }
    if (adaptable && !labelByKey.get(component.getString("key"))
        .equals(component.getString("label"))) {
      metric.setLabelHistory(component.getString("label"));
    }
    return metric;
  }

  public void updateDecimalMetric(JSONObject submission, JSONObject component, MetricForexRateInfoDto forexRateInfo, MetricValueDto metric,
      String value) {
    if (component.optJSONObject("properties").has("formula")) {
      metric.setHasFormula(true);
      metric.setMutable(
          component.optJSONObject("properties").optJSONObject("formula").optBoolean("isMutable"));
      JSONArray members = component.getJSONObject("properties").getJSONObject("formula")
          .getJSONArray("formulaMembers");
      for (int i = 0; i < members.length(); i++) {
        metric.getFormulaMembersKeys().add(members.getJSONObject(i).getString("key"));
      }
    }
    if (component.getJSONObject("properties").getBoolean("hasUnit")) {
      metric.setWithUnit(true);
      boolean isCurrencyUnit = component.getJSONObject("properties").getJSONObject("unit")
          .getString("nature").equals("currency");
      metric.setCurrencyUnit(isCurrencyUnit);
      if (!isCurrencyUnit) { //Decimal with unit type Currency no longer has a specific unit but is determined by LCY/FCY
        ParameterDto unit = new ParameterDto();
        if (component.getJSONObject("properties").getJSONObject("unit").getBoolean("isMutable")) {
          metric.setMutable(true);
          if (submission.optJSONObject(component.getString("key")) != null
              && submission.getJSONObject(component.getString("key")).has("_unit")) {
            unit.setId(submission.getJSONObject(component.getString("key")).getJSONObject("_unit")
                .getLong("id"));
            unit.setValue(
                submission.getJSONObject(component.getString("key")).getJSONObject("_unit")
                    .getString("value"));
          }
          metric.setUnit(unit);
        } else {
          metric.setMutable(false);
          unit.setId(
              component.getJSONObject("properties").getJSONObject("unit").getJSONObject("value")
                  .getLong("id"));
          unit.setValue(
              component.getJSONObject("properties").getJSONObject("unit").getJSONObject("value")
                  .getString("value"));
          metric.setUnit(unit);
        }
      } else { //Decimal with unit type Currency apply forex Rate if getting fcy
        metric.setValue(
            metricExchangeRateService.getMetricValueAfterForexConversion(value, forexRateInfo));
      }
    } else {
      metric.setWithUnit(false);
    }
  }

  public boolean metricExistInSubmission(MetricValueDto metricDto, JSONObject submission) {
    return submission.has(metricDto.getKey());
  }

}
