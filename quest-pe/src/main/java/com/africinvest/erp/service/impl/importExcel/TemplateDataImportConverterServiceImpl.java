package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.DeliverableException;
import com.africinvest.erp.exception.DeliverableIncorrectMetricValueException;
import com.africinvest.erp.exception.DeliverableTokenIdentifierIsUndefinedException;
import com.africinvest.erp.repository.parameter.OrderedParameterRepository;
import com.africinvest.erp.service.importExcel.ITemplateDataImportConverterService;
import com.africinvest.erp.service.importExcel.ITemplateDataImportExtractorService;
import com.africinvest.utils.constants.DateFormatConstants;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TemplateDataImportConverterServiceImpl implements ITemplateDataImportConverterService {

  public static final int SCENARIO_INDEX = 2;
  public static final int SCENARIO_LENGTH = 2;
  public static final int EXPECTED_TOKEN_COUNT = 3;
  public static final int STANDARD_TOKEN_LENGTH = 4;
  public static final int TOKEN_ARRAY_SIZE = 3;

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final OrderedParameterRepository orderedParameterRepository;

  private final ITemplateDataImportExtractorService templateDataImportExtractorService;

  @Override
  public Object convertValue(Cell cell, JSONObject schema) throws DeliverableException {
    if (cell == null || cell.getCellType() == HSSFCell.CELL_TYPE_BLANK) {
      return null;
    }
    if (schema == null) {
      throw new DeliverableException(
          "Error: Some labels doesn't match template definition, please verify metric's labels in the excel or export an empty template");
    }
    Object result;
    MetricReportingFormatEnum inputType = templateDataImportExtractorService.extractMetricInputType(
        schema.getString("key"));
    switch (inputType) {
      case DATE:
        Date date = null;
        SimpleDateFormat simpleDateFormat;
        simpleDateFormat = new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY);
        result = simpleDateFormat.format(getDateValue(cell)) + "T12:00:00.000Z";
        break;
      case TEXT:
        if (cell.getCellType() == Cell.CELL_TYPE_STRING) {
          result = cell.getStringCellValue();
        } else {
          throw new DeliverableIncorrectMetricValueException("cell format must be text");
        }
        break;
      case YES_NO:
        if (cell.getCellType() == Cell.CELL_TYPE_STRING) {
          if (!cell.getStringCellValue().equalsIgnoreCase("yes")
              && !cell.getStringCellValue().equalsIgnoreCase("no")) {
            throw new DeliverableIncorrectMetricValueException("value must be 'yes' or 'no'");
          }
          result = cell.getStringCellValue();
        } else {
          throw new DeliverableIncorrectMetricValueException();
        }
        break;
      case SELECTION:
        if (cell.getCellType() == Cell.CELL_TYPE_STRING) {
          List<Object> definedSuggestionsList = schema.getJSONObject("properties")
              .getJSONArray("suggestions")
              .toList();
          if (!definedSuggestionsList.contains(cell.getStringCellValue())) {
            throw new DeliverableIncorrectMetricValueException(
                "value must be equals " + suggestionsListToString(definedSuggestionsList));
          }
          result = cell.getStringCellValue();
        } else {
          throw new DeliverableIncorrectMetricValueException("cell format must be text");
        }
        break;
      case DECIMAL:
        if (cell.getCellType() == Cell.CELL_TYPE_NUMERIC && !DateUtil.isCellDateFormatted(cell)) {
          JSONObject decimalValue = new JSONObject();
          String formattedValue = BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
          decimalValue.put("_value", formattedValue);
          decimalValue.put("_mutated", false);
          if (schema.getJSONObject("properties").getBoolean("hasUnit") == true) {
            if (schema.getJSONObject("properties").getJSONObject("unit").getBoolean("isMutable")
                == true) {
              JSONObject unit = new JSONObject();
              unit.put("id", 1);
              unit.put("value", "");
              decimalValue.put("_unit", unit);
            }
          }
          result = decimalValue;
        } else {
          throw new DeliverableIncorrectMetricValueException();
        }
        break;
      default:
        throw new DeliverableIncorrectMetricValueException();
    }
    return result;
  }

  public String suggestionsListToString(List<Object> definedSuggestionsList) {
    return StringUtils.arrayToDelimitedString(definedSuggestionsList.toArray(), " or ");
  }

  @Override
  public Period createPeriodFromIdentifier(String identifier)
      throws DeliverableTokenIdentifierIsUndefinedException {
    Period result;
    DatePeriodEnum periodOrDate = templateDataImportExtractorService.extractPeriodOrDateFromIdentifier(
        identifier);
    switch (periodOrDate) {
      case PERIOD:
        String[] tokens = tokenizeIdentifierToStringArray(identifier);
        int i = 0;
        YearTypeEnum yearType = null;
        //if (tokens.length == 4) {
        yearType = createYearTypeEnumFromToken(tokens[0]);
        if (yearType != null) {
          i += 1;
        }
        //}
        AbstractMap.SimpleEntry<PeriodTypeEnum, String> pairPeriodTypeValue = createPairPeriodTypeValueFromToken(
            tokens[i]);
        if (pairPeriodTypeValue == null) {
          i = i - 1;
        }
        Integer year = createYearFromToken(tokens[i + 1]);
        OrderedParameter scenario = null;

        if ((tokens.length == EXPECTED_TOKEN_COUNT && yearType == null) || tokens.length == STANDARD_TOKEN_LENGTH) {
          scenario = createScenarioFromToken(tokens[i + SCENARIO_LENGTH]);
        }

        if (pairPeriodTypeValue == null) {
          result = new Period(periodOrDate, yearType, null, null,
              year, scenario, identifier);
        } else {
          result = new Period(periodOrDate, yearType, pairPeriodTypeValue.getKey(),
              pairPeriodTypeValue.getValue(),
              year, scenario, identifier);
        }

        break;
      case DATE:
        tokens = tokenizeIdentifierToStringArray(identifier);
        yearType = createYearTypeEnumFromToken(tokens[0]);
        Date exactDate = templateDataImportExtractorService.extractExactDateFromToken(tokens[1]);
        scenario = createScenarioFromToken(tokens[SCENARIO_INDEX]);
        result = new Period(periodOrDate, yearType, exactDate, scenario, identifier);
        break;
      default:
        throw new DeliverableTokenIdentifierIsUndefinedException();
    }
    return result;
  }

  public AbstractMap.SimpleEntry<PeriodTypeEnum, String> createPairPeriodTypeValueFromToken(
      String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    AbstractMap.SimpleEntry<PeriodTypeEnum, String> result;
    if (token.equals("Annual") || token.equals("1Y")) {
      result = new AbstractMap.SimpleEntry<>(PeriodTypeEnum.ANNUAL, null);
    } else {
      PeriodTypeEnum periodType = templateDataImportExtractorService.extractPeriodTypeEnumFromToken(
          token);
      if (periodType == null) {
        return null;
      }
      String value = templateDataImportExtractorService.extractValueFromToken(token, periodType);
      result = new AbstractMap.SimpleEntry<>(periodType, value);
    }
    return result;
  }

  public String[] tokenizeIdentifierToStringArray(String identifier) {
    String[] tokens = StringUtils.tokenizeToStringArray(identifier, ".");
    if ((tokens.length == TOKEN_ARRAY_SIZE) && !identifier.contains("/")
        && (identifier.contains("CY") || identifier.contains("FY"))) {
      //tokens = insertToken(tokens, "Annual", 2);
    }
    return tokens;
  }

  public OrderedParameter createScenarioFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    List<OrderedParameter> scenario = orderedParameterRepository.findScenariosByCodeSearch(token,
        ParameterTypeEnum.DELIVERABLE_SCENARIO);
    if (scenario == null || scenario.size() > 1) {
      throw new DeliverableTokenIdentifierIsUndefinedException();
    } else {
      return scenario.get(0);
    }
  }

  public Integer createYearFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    try {
      return Integer.parseInt(token);
    } catch (RuntimeException e) {
      throw new DeliverableTokenIdentifierIsUndefinedException();
    }
  }

  public YearTypeEnum createYearTypeEnumFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException {
    if (token.equalsIgnoreCase("FY")) {
      return YearTypeEnum.FISCAL_YEAR;
    } else if (token.equalsIgnoreCase("CY")) {
      return YearTypeEnum.CALENDAR_YEAR;
    } else {
      return null;
    }
  }

  private Date getDateValue(Cell cell) {
    Date date = null;
    DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    if (cell.getCellType() == Cell.CELL_TYPE_NUMERIC) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formater.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        logger.error("An error occurred", e);
      }
    }
    return date;
  }
}
