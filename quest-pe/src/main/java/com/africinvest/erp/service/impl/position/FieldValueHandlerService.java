package com.africinvest.erp.service.impl.position;

import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CurrencyEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import static org.jopendocument.util.convertor.NumberConvertor.toBigDecimal;

@SuppressWarnings("unused")
@Service
public class FieldValueHandlerService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  public static final Map<String, String> FIELD_LABEL_TO_PROPERTY = Map.ofEntries(
          Map.entry("Amount In Fcy", "amountInFcy"),
          Map.entry("Amount In Lcy", "amountInLcy"),
          Map.entry("Exchange Rate", "exchangeRate"),
          Map.entry("Number Of Shares", "numberOfShares"),
          Map.entry("Price Per Share", "pricePerShare"),
          Map.entry("Nominal Value", "nominalValue"),
          Map.entry("Avg Cost Price Per Share", "averageCostPricePerShare"),
          Map.entry("Balance Loan", "balanceLoan"),
          Map.entry("Number of CB", "numberOfCB"),
          Map.entry("Price Per CB", "pricePerCB"),
          Map.entry("Exit Type", "exitType"),
          Map.entry("Valuation Method", "valuationMethod"),
          Map.entry("Pre-money Valuation", "preMoneyValuation"),
          Map.entry("Post-money Valuation", "postMoneyValuation"),
          Map.entry("Ebitda multiples", "ebitdaMultiple"),
          Map.entry("Year Of Reference", "yearOfReference"),
          Map.entry("Sales Multiple", "salesMultiple"),
          Map.entry("PER", "per"),
          Map.entry("Price To Book", "priceToBook"),
          Map.entry("Currency", "currency"),
          Map.entry("Amount invested/received by SPV", "amountInvestedInSPV"),
          Map.entry("Loan", "loan"),
          Map.entry("Stage", "cashflowStage"),
          Map.entry("Realized", "realized"),
          Map.entry("options", "options"),
          Map.entry("Calculation method", "calculationMethod")
  );


  public Object getPositionValue(PositionFieldsDto positionFieldsDto, PositionDto positionDto) {
    return getFieldValue(positionFieldsDto.getLabel(), positionDto);
  }

  public void setPositionValue(PositionFieldsDto positionFieldsDto, PositionDto positionDto, Object value) {
    setFieldValue(positionFieldsDto.getLabel(), positionDto, value);
  }
  public Object  getCashflowValue( FundCashflow entity,
                                 HashMap<String, List<CashflowFieldSingularValue>> cashflowFieldsValuesMap,
                                 CashflowFields cashflowField)
  {
    Object value="";

    if(cashflowField.isStaticField())
    {
      try {
        String fieldName=FIELD_LABEL_TO_PROPERTY.get(cashflowField.getLabel());
        Field field = FundCashflow.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        value = field.get(entity);
      }
      catch (NoSuchFieldException | IllegalAccessException e) {
        logger.error("An error occurred", e);
      }

    }
    else
    {
      List<CashflowFieldSingularValue> singularValues= cashflowFieldsValuesMap.get(cashflowField.getLabelKey());

      if(cashflowField.getFieldType().equals(CashflowFieldTypeEnum.NUMBER))
      {
        try {
          if(singularValues!=null &&!singularValues.isEmpty())
          {
            CashflowFieldSingularValue singularValue=singularValues.get(0);
            value = (singularValue != null && singularValue.getValue() != null)
                    ? Double.parseDouble(singularValue.getValue())
                    : 0.0;
          }
          else
          {
            value=0.0;
          }

        } catch (NumberFormatException e) {
          value = 0.0;
        }

      }

      else if(cashflowField.getFieldType().equals(CashflowFieldTypeEnum.MULTICURRENCY))
      {
        if(singularValues!=null &&!singularValues.isEmpty()) {
          CashflowFieldSingularValue singularValue = singularValues.get(0);
          value = singularValue != null ? singularValue.getAmountValue() : new MultiCurrencyAmount();
        }
        else {
          value =new MultiCurrencyAmount();
        }
      }
      else
      {
        if(!singularValues.isEmpty()) {
          CashflowFieldSingularValue singularValue = singularValues.get(0);
          value= singularValue!=null?singularValue.getValue() : "";
        }
      }

    }
    return   value;
  }
  public String  getCashflowStringValue(FundCashflow entity,
                                        HashMap<String, List<CashflowFieldSingularValue>> cashflowFieldsValuesMap,
                                        CashflowFields cashflowField, CurrencyEnum currency)
  {
    Object value = getCashflowValue(entity,cashflowFieldsValuesMap,cashflowField);
    if (value == null) {
      return "";
    }

    if (value instanceof Parameter p) {
      return p.getValue();
    }

    if (value instanceof Currency c) {
      return c.getName();
    }

    if (value instanceof Enum<?>) {
      return ((Enum<?>) value).name();
    }

    if (value instanceof Double d) {
        return String.valueOf(d);
    }
    if (value instanceof MultiCurrencyAmount m) {
        return switch (currency) {
            case COMPANY -> String.valueOf(m.getAmountCC());
            case FUND -> String.valueOf(m.getAmountFC());
            default -> String.valueOf(m.getAmountIC());
        };
    }
    return value.toString();
  }
  public String getCashflowDisplayLabel(String template,FundCashflow cashflow, Map<String, CashflowFields> cashflowFieldsMap) {
    if (template == null ) {
      return template;
    }

    Set<String> keys=extractKeys(template);
    Map<String, String> values=buildValuesMap(keys,cashflow,CurrencyEnum.INSTRUMENT,cashflowFieldsMap);
    Pattern pattern = Pattern.compile("\\$\\{([^}]+)}");
    Matcher matcher = pattern.matcher(template);

    StringBuffer result = new StringBuffer();

    while (matcher.find()) {
      String key = matcher.group(1);

      String replacement = values.getOrDefault(key, "");
      matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
    }

    matcher.appendTail(result);

    return result.toString();
  }
  public Set<String> extractKeys(String template) {
    Set<String> keys = new HashSet<>();

    if (template == null) return keys;

    Pattern pattern = Pattern.compile("\\$\\{([^}]+)}");
    Matcher matcher = pattern.matcher(template);

    while (matcher.find()) {
      keys.add(matcher.group(1).trim());
    }

    return keys;
  }
  public Map<String, String> buildValuesMap(
          Set<String> keys,
          FundCashflow entity,
          CurrencyEnum currencyEnum,
          Map<String, CashflowFields> cashflowFieldsMap
  ) {

    Map<String, String> values = new HashMap<>();
    HashMap<String, List<CashflowFieldSingularValue>> cashflowFieldsValuesMap= new HashMap<>();


    if(entity.getCashflowFieldValues()!=null)
    {
      entity.getCashflowFieldValues().forEach(cashflowFieldValues -> {

        if(cashflowFieldValues.getCashflowField()!=null && cashflowFieldValues.getCashflowField().isActive()&& !cashflowFieldValues.getCashflowField().isPrincipalField())
        {
          cashflowFieldsValuesMap.put(cashflowFieldValues.getCashflowField().getLabelKey(),cashflowFieldValues.getValues());

        }
      });
    }

    for (String key : keys) {

      CashflowFields field = cashflowFieldsMap.getOrDefault(key,null);
      String value="";
      if (field != null) {
        value = getCashflowStringValue(
                entity,
                cashflowFieldsValuesMap,
                field,
                currencyEnum
        );
        values.put(key, value);
      } else {
        value = switch (key) {
          case "fund" -> entity.getFund() != null ? entity.getFund().getName() : "";
          case "company" -> entity.getCompany() != null ? entity.getCompany().getName() : "";
          case "instrument" -> entity.getInstrument() != null ? entity.getInstrument().getName() : "";
          case "subFund" -> entity.getSubFund() != null
                  ? String.valueOf(entity.getSubFund().getReleaseYear())
                  : "";
          case "transactionNature" -> entity.getTransactionNature() != null
                  ? entity.getTransactionNature().getCode()
                  : "";
          case "investmentScope" -> entity.getInvestmentScope() != null
                  ? entity.getInvestmentScope().name()
                  : "";
          case "date" -> entity.getDate() != null
                  ? formatDate(entity.getDate())
                  : "";
          default -> "";
        };
        values.put(key, value);
      }
    }

    return values;
  }
  public String formatDate(Date date) {
    if (date == null) return "";

    return new SimpleDateFormat("dd_MM_yyyy").format(date);
  }




  public Object add(Object value1, Object value2) {
    if (value1 == null && value2 == null) {
      return null;
    }
    if (value1 == null) {
      return value2;
    }
    if (value2 == null) {
      return value1;
    }
    if (value1 instanceof MultiCurrencyAmount amount && value2 instanceof MultiCurrencyAmount amount1) {
      return addReduceMultiCurrencyAmounts(amount, amount1, true);
    }
    if (value1 instanceof Number number && value2 instanceof Number number1) {
      if (isFloatingPoint(number) || isFloatingPoint(number1)) {
        return number.doubleValue() + number1.doubleValue();
      } else {
        return number.longValue() + number1.longValue();
      }
    }
    throw new IllegalArgumentException("Unsupported types for addition: " +
        value1.getClass().getName() + " and " + value2.getClass().getName());
  }
  public Object div(Object value1, Object value2) {
    if (value1 == null || value2 == null) {
      return null;
    }
    if (value1 instanceof Number number && value2 instanceof Number number1) {
        return numberDiv(number,number1);
      }
    if (value1 instanceof MultiCurrencyAmount amount && value2 instanceof MultiCurrencyAmount amount1) {
      return multiCurrencyAmountsDiv(amount, amount1);
    }
    if (value1 instanceof MultiCurrencyAmount amount && value2 instanceof Number number) {
      return multiCurrencyAmountNumberDiv(amount, number);
    }
    throw new IllegalArgumentException("Unsupported types for division: " +
            value1.getClass().getName() + " and " + value2.getClass().getName());
    }

  public BigDecimal numberDiv(Number value1,Number value2) {
    final double EPSILON = 1e-9;
    if(Math.abs(value2.doubleValue()) < EPSILON) {
    if(Math.abs(value1.doubleValue()) < EPSILON) {
      return toBigDecimal(0);
    }
    throw new ArithmeticException("Division by zero");
  }

    BigDecimal bd1 = toBigDecimal(value1);
    BigDecimal bd2 = toBigDecimal(value2);

    // Précision de 10 décimales et arrondi standard
    return bd1.divide(bd2, 10, RoundingMode.HALF_UP);


  }

  public Object subtract(Object value1, Object value2) {
    if (value1 == null && value2 == null) {
      return null;
    }
    if (value1 == null) {
      if (value2 instanceof Number number) {
        return -number.doubleValue();
      }
      if (value2 instanceof MultiCurrencyAmount amount) {
        return negateMultiCurrencyAmount(amount);
      }
      throw new IllegalArgumentException("Unsupported type for subtraction: " + value2.getClass().getName());
    }
    if (value2 == null) {
      return value1;
    }
    if (value1 instanceof MultiCurrencyAmount amount && value2 instanceof MultiCurrencyAmount amount1) {
      return addReduceMultiCurrencyAmounts(amount, amount1, false);
    }
    if (value1 instanceof Number number && value2 instanceof Number number1) {
      if (isFloatingPoint(number) || isFloatingPoint(number1)) {
        return number.doubleValue() - number1.doubleValue();
      } else {
        return number.longValue() - number1.longValue();
      }
    }
    throw new IllegalArgumentException("Unsupported types for subtraction: " +
        value1.getClass().getName() + " and " + value2.getClass().getName());
  }

  private MultiCurrencyAmount addReduceMultiCurrencyAmounts(MultiCurrencyAmount mca1, MultiCurrencyAmount mca2, boolean add) {
    BigDecimal newAmountIC = new BigDecimal("0.0");
    BigDecimal newAmountCC = new BigDecimal("0.0");
    BigDecimal newAmountFC = new BigDecimal("0.0");
    if (mca1.getAmountIC() != null && mca2.getAmountIC() != null) {
      newAmountIC = add ? mca1.getAmountIC().add(mca2.getAmountIC()) : mca1.getAmountIC().subtract(mca2.getAmountIC());
    }
    if (mca1.getAmountCC() != null && mca2.getAmountCC() != null) {
      newAmountCC = add ? mca1.getAmountCC().add(mca2.getAmountCC()) : mca1.getAmountCC().subtract(mca2.getAmountCC());
    }
    if (mca1.getAmountFC() != null && mca2.getAmountFC() != null) {
      newAmountFC = add ? mca1.getAmountFC().add(mca2.getAmountFC()) : mca1.getAmountFC().subtract(mca2.getAmountFC());
    }
    return new MultiCurrencyAmount(newAmountIC, newAmountCC, newAmountFC);
  }
  private MultiCurrencyAmount multiCurrencyAmountsDiv(MultiCurrencyAmount value1, MultiCurrencyAmount value2)
  {
    BigDecimal newAmountIC = new BigDecimal("0.0");
    BigDecimal newAmountCC = new BigDecimal("0.0");
    BigDecimal newAmountFC = new BigDecimal("0.0");
    if (value1.getAmountIC() != null && value2.getAmountIC() != null) {
      newAmountIC=  numberDiv(value1.getAmountIC(),value2.getAmountIC());

    }
    if (value1.getAmountCC() != null && value2.getAmountCC() != null) {
      newAmountCC=  numberDiv(value1.getAmountIC(),value2.getAmountIC());
    }
    if (value1.getAmountFC() != null && value2.getAmountFC() != null) {
      newAmountFC=  numberDiv(value1.getAmountIC(),value2.getAmountIC());
    }
    return new MultiCurrencyAmount(newAmountIC, newAmountCC, newAmountFC);
  }

  private MultiCurrencyAmount multiCurrencyAmountNumberDiv(MultiCurrencyAmount value1, Number value2)
  {
    BigDecimal newAmountIC = new BigDecimal("0.0");
    BigDecimal newAmountCC = new BigDecimal("0.0");
    BigDecimal newAmountFC = new BigDecimal("0.0");
    if (value1.getAmountIC() != null && value2 != null) {
      newAmountIC=  numberDiv(value1.getAmountIC(),value2);

    }
    if (value1.getAmountCC() != null && value2 != null) {
      newAmountCC=  numberDiv(value1.getAmountIC(),value2);
    }
    if (value1.getAmountFC() != null && value2 != null) {
      newAmountFC=  numberDiv(value1.getAmountIC(),value2);
    }
    return new MultiCurrencyAmount(newAmountIC, newAmountCC, newAmountFC);
  }

  private MultiCurrencyAmount negateMultiCurrencyAmount(MultiCurrencyAmount mca) {
    BigDecimal negatedAmountIC = mca.getAmountIC() != null ? mca.getAmountIC().negate() : null;
    BigDecimal negatedAmountCC = mca.getAmountCC() != null ? mca.getAmountCC().negate() : null;
    BigDecimal negatedAmountFC = mca.getAmountFC() != null ? mca.getAmountFC().negate() : null;
    return new MultiCurrencyAmount(negatedAmountIC, negatedAmountCC, negatedAmountFC);
  }

  private boolean isFloatingPoint(Number number) {
    return number instanceof Double || number instanceof Float;
  }

  private Object getFieldValue(String label, Object dto) {
    try {
      String fieldName = toCamelCase(label);
      Field field = dto.getClass().getDeclaredField(fieldName);
      field.setAccessible(true);
      return field.get(dto);
    } catch (NoSuchFieldException | IllegalAccessException e) {
      System.err.printf("Field not found or inaccessible: %s in class %s%n", label, dto.getClass().getSimpleName());
      return null;
    }
  }

  private void setFieldValue(String label, Object dto, Object value) {
    try {
      String fieldName = toCamelCase(label);
      Field field = dto.getClass().getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(dto, value);
    } catch (NoSuchFieldException | IllegalAccessException e) {
      System.err.printf("Field not found or inaccessible: %s in class %s%n", label, dto.getClass().getSimpleName());
    }
  }

  private String toCamelCase(String label) {
    StringBuilder result = new StringBuilder();
    boolean capitalizeNext = false;

    for (char c : label.toCharArray()) {
      if (c == ' ') {
        capitalizeNext = true;
      } else {
        result.append(capitalizeNext ? Character.toUpperCase(c) : Character.toLowerCase(c));
        capitalizeNext = false;
      }
    }

    return result.toString();
  }

  private String exceptionCamelCase(String label) {
    String camelCase = "";
    return camelCase;
  }
    public  Number parseNumber(String value) {
        if (value == null || value.isEmpty()  || value.equals("null")) {
            return null;
        }
        try {
            // Essayer int
            return Integer.valueOf(value);
        } catch (NumberFormatException e1) {
            try {
                // Essayer long
                return Long.valueOf(value);
            } catch (NumberFormatException e2) {
                try {
                    // Essayer double
                    return Double.valueOf(value);
                } catch (NumberFormatException e3) {
                    throw new IllegalArgumentException("Valeur non numérique : " + value);
                }
            }
        }
    }


}

