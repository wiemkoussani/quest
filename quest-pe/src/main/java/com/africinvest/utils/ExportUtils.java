package com.africinvest.utils;

import com.africinvest.utils.constants.RegexConstants;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFDataValidationHelper;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.*;

public class ExportUtils {

  public static String csvInjectionProtection(String cellValue) {
    if (!checkValidPhone(cellValue) || cellValue.startsWith("-") || cellValue.startsWith("=")
        || cellValue.startsWith("@")) {
      return "#Error";
    } else {
      return cellValue;
    }
  }

  // public static String html2text(String html) {
  // return Jsoup.parse(html).text();
  // }
  private static Boolean checkValidPhone(String value) {
    if (value.startsWith("+")) {
      String number = value.substring(1);
      return StringUtils.isNumericSpace(number);
    } else {
      return true;
    }
  }

  public static XSSFDataValidation formatDropDownList(XSSFRow row, List<String> entries,
      CellRange range) {
    XSSFDataValidation validation = null;
    String[] options = new String[entries.size()];
    for (int i = 0; i < entries.size(); i++) {
      options[i] = (i != 0) ? "\"" : "";
      options[i] += entries.get(i);
      options[i] += (i != entries.size()) ? "\"" : "";
    }
    XSSFDataValidationHelper dvHelper = new XSSFDataValidationHelper((XSSFSheet) row.getSheet());
    XSSFDataValidationConstraint dvConstraint = (XSSFDataValidationConstraint) dvHelper
        .createExplicitListConstraint(options);
    CellRangeAddressList cellRange = new CellRangeAddressList(range.getFirstRow(),
        range.getLastRow(),
        range.getFirstColumn(), range.getLastColumn());
    validation = (XSSFDataValidation) dvHelper.createValidation(dvConstraint, cellRange);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    return validation;
  }

  public static DataValidation formatDropDownList(HSSFRow row, List<String> entries,
      CellRange range) {
    DataValidation validation = null;
    String[] options = new String[entries.size()];
    for (int i = 0; i < entries.size(); i++) {
      // options[i] = (i != 0) ? "\"" : "";
      options[i] = entries.get(i);
      // options[i] += (i != entries.size()) ? "\"" : "";
    }
    HSSFDataValidationHelper dvHelper = new HSSFDataValidationHelper((HSSFSheet) row.getSheet());
    DataValidationConstraint dvConstraint = (DataValidationConstraint) dvHelper
        .createExplicitListConstraint(options);
    CellRangeAddressList cellRange = new CellRangeAddressList(range.getFirstRow(),
        range.getLastRow(),
        range.getFirstColumn(), range.getLastColumn());
    validation = (DataValidation) dvHelper.createValidation(dvConstraint, cellRange);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    return validation;
  }

  public static DataValidation formatDropDownList(Row row, List<String> entries, CellRange range) {
    DataValidation validation = null;
    String[] options = new String[entries.size()];
    for (int i = 0; i < entries.size(); i++) {
      // options[i] = (i != 0) ? "\"" : "";
      options[i] = entries.get(i);
      // options[i] += (i != entries.size()) ? "\"" : "";
    }
    DataValidationHelper dvHelper = row.getSheet().getDataValidationHelper();
    DataValidationConstraint dvConstraint = dvHelper.createExplicitListConstraint(options);
    CellRangeAddressList cellRange = new CellRangeAddressList(range.getFirstRow(),
        range.getLastRow(),
        range.getFirstColumn(), range.getLastColumn());
    validation = (DataValidation) dvHelper.createValidation(dvConstraint, cellRange);
    validation.setShowErrorBox(true);
    validation.createErrorBox("Invalid Data", "Please provide valid data from the list.");
    return validation;
  }

  public static String getCustomFieldUniqueConstraintName(Map<String, Integer> fieldNameOccurrences, String fieldName) {
    if (fieldNameOccurrences.containsKey(fieldName)) {
      int count = fieldNameOccurrences.get(fieldName);
      fieldNameOccurrences.put(fieldName, count + 1);
      fieldName += (count);
    } else {
      fieldNameOccurrences.put(fieldName, 1);
    }
    String fieldNameConstraint = fieldName.replaceAll(RegexConstants.NON_ALPHANUMERIC, "");
    return fieldNameConstraint;
  }

  public static List<String> sort(List<String> list) {
    if (list.isEmpty()) {
      return list;
    } else {
      return list.stream()
          .sorted(Comparator.nullsFirst(Comparator.naturalOrder())).
          collect(Collectors.toList());
    }
  }

}
