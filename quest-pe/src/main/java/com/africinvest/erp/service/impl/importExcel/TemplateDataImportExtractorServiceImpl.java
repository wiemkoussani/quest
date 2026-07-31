package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.MonthEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.exception.DeliverableTemplateNotFoundException;
import com.africinvest.erp.exception.DeliverableTokenIdentifierIsUndefinedException;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import com.africinvest.erp.repository.deliverable.TemplateRepository;
import com.africinvest.erp.service.importExcel.ITemplateDataImportExtractorService;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TemplateDataImportExtractorServiceImpl implements ITemplateDataImportExtractorService {

  public static final int STARTING_PERIOD_INDEX = 1;
  public static final int MAX_MONTH_INDEX = 12;
  public static final int MAX_QUARTER_INDEX = 4;
  public static final int MAX_HALF_YEAR_INDEX = 2;

  private final TemplateRepository templateRepository;

  private final TemplateInstanceRepository templateInstanceRepository;

  @Override
  public Object initValue(JSONObject schema) {
    Object result;
    MetricReportingFormatEnum inputType = extractMetricInputType(schema.getString("key"));
    switch (inputType) {
      case DATE:
        result = null;
        break;
      case TEXT:
        result = "";
        break;
      case YES_NO:
        result = null;
        break;
      case SELECTION:
        List<Object> definedSuggestionsList = schema.getJSONObject("properties")
            .getJSONArray("suggestions")
            .toList();
        result = null;
        if (!definedSuggestionsList.isEmpty()) {
          result = definedSuggestionsList.get(0);
        }
        break;
      case DECIMAL:
        JSONObject decimalValue = new JSONObject();
        decimalValue.put("_value", JSONObject.NULL);
        decimalValue.put("_mutated", false);
//        if (schema.getJSONObject("properties").getBoolean("hasUnit") == true) {
//          if (schema.getJSONObject("properties").getJSONObject("unit").getBoolean("isMutable")
//              == true) {
        JSONObject unit = new JSONObject();
        unit.put("id", 1);
        unit.put("value", "");
        decimalValue.put("_unit", unit);
//          } else {
//            JSONObject unit = new JSONObject();
//            unit.put("id",
//                schema.getJSONObject("properties").getJSONObject("unit").getJSONObject("value")
//                    .getLong("id"));
//            unit.put("value",
//                schema.getJSONObject("properties").getJSONObject("unit").getJSONObject("value")
//                    .getString("value"));
//            decimalValue.put("_unit", unit);
//          }
//        }
        result = decimalValue;

        break;
      default:
        result = null;
    }
    return result;
  }

  @Override
  public MetricReportingFormatEnum extractMetricInputType(String key) {
    return MetricReportingFormatEnum.valueOf(key.replaceAll(RegexConstants.METRIC_KEY_SANITIZATION_PATTERN, ""));
  }

  @Override
  public Date extractExactDateFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    DateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    try {
      return dateFormat.parse(token);
    } catch (ParseException e) {
      throw new DeliverableTokenIdentifierIsUndefinedException();
    }
  }

  @Override
  public DatePeriodEnum extractPeriodOrDateFromIdentifier(String identifier) {
    if (identifier.contains("/")) {
      return DatePeriodEnum.DATE;
    } else {
      return DatePeriodEnum.PERIOD;
    }
  }

  @Override
  public String extractValueFromToken(String token, PeriodTypeEnum periodType)
      throws DeliverableTokenIdentifierIsUndefinedException {
    Short index = Short.parseShort(token.substring(0, token.length() - 1));
    String result;
    switch (periodType) {
      case MONTH:
        if (index >= STARTING_PERIOD_INDEX && index <= MAX_MONTH_INDEX) {
          result = (MonthEnum.values()[index - 1]).toString();
        } else {
          throw new DeliverableTokenIdentifierIsUndefinedException();
        }
        break;
      case QUARTER:
        if (index >= STARTING_PERIOD_INDEX && index <= MAX_QUARTER_INDEX) {
          result = "Q" + index;
        } else {
          throw new DeliverableTokenIdentifierIsUndefinedException();
        }
        break;
      case HALF_YEAR:
        if (index >= STARTING_PERIOD_INDEX && index <= MAX_HALF_YEAR_INDEX) {
          result = "H" + index;
        } else {
          throw new DeliverableTokenIdentifierIsUndefinedException();
        }
        break;
      default:
        throw new DeliverableTokenIdentifierIsUndefinedException();
    }
    return result;
  }

  @Override
  public PeriodTypeEnum extractPeriodTypeEnumFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    Character lastLetter = token.charAt(token.length() - 1);

    if (lastLetter.equals('M')) {
      return PeriodTypeEnum.MONTH;
    } else if (lastLetter.equals('Q')) {
      return PeriodTypeEnum.QUARTER;
    } else if (lastLetter.equals('H')) {
      return PeriodTypeEnum.HALF_YEAR;
    } else if (lastLetter.equals('Y')) {
      return PeriodTypeEnum.ANNUAL;
    } else {
      return null;
    }
  }

  @Override
  public Map<String, JSONObject> extractLabelToJSONSchemaMap(JSONObject templateSchemaJSON) {
    Map<String, JSONObject> result = new LinkedHashMap<>();
    JSONArray componentsJSON = templateSchemaJSON.getJSONArray("components");
    for (int i = 0; i < componentsJSON.length(); i++) {
      JSONObject indicatorGroupJSON = componentsJSON.getJSONObject(i);
      String indicatorGroupLabel = indicatorGroupJSON.getString("label");
      JSONArray indicatorGroupComponentsJSON = indicatorGroupJSON.getJSONArray("components");
      for (int j = 0; j < indicatorGroupComponentsJSON.length(); j++) {
        JSONObject indicatorJSON = indicatorGroupComponentsJSON.getJSONObject(j);
        // result.put(indicatorJSON.getString("label"), indicatorJSON);
        result.put(indicatorGroupLabel + " " + indicatorJSON.getString("label"), indicatorJSON);
      }
    }
    return result;
  }

  @Override
  public Map<String, List<String>> extractLabelGroups(JSONObject templateSchemaJSON) {
    Map<String, List<String>> result = new LinkedHashMap<>();
    JSONArray componentsJSON = templateSchemaJSON.getJSONArray("components");
    for (int i = 0; i < componentsJSON.length(); i++) {
      JSONObject indicatorGroupJSON = componentsJSON.getJSONObject(i);
      String indicatorGroupLabel = indicatorGroupJSON.getString("label");
      JSONArray indicatorGroupComponentsJSON = indicatorGroupJSON.getJSONArray("components");
      for (int j = 0; j < indicatorGroupComponentsJSON.length(); j++) {
        JSONObject indicatorJSON = indicatorGroupComponentsJSON.getJSONObject(j);
        // result.put(indicatorJSON.getString("label"), indicatorJSON);
        List<String> keys = new ArrayList<>(result.keySet());
        if (keys.indexOf(indicatorJSON.getString("label")) < 0) {
          List<String> groups = new ArrayList<>();
          groups.add(indicatorGroupLabel);
          result.put(indicatorJSON.getString("label"), groups);
        } else {
          result.get(indicatorJSON.getString("label")).add(indicatorGroupLabel);
        }
        // result.put(indicatorGroupLabel + " " + indicatorJSON.getString("label"),
        // indicatorJSON);
      }
    }
    return result;
  }

  @Override
  public TemplateInstance extractLastTemplateInstance(String templateName)
      throws DeliverableTemplateNotFoundException {

    Template template = templateRepository.findFirstByName(templateName);
    if (template == null) {
      throw new DeliverableTemplateNotFoundException(
          "Error: No template found named " + templateName);
    }
    TemplateInstance templateInstance = templateInstanceRepository
        .findFirstByTemplateIdOrderByCreationTimeDesc(template.getId());
    if (templateInstance == null) {
      throw new DeliverableTemplateNotFoundException(
          "Error: No template found named " + templateName);
    }
    return templateInstance;
  }
}
