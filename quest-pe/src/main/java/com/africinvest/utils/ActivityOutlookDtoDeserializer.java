package com.africinvest.utils;

import com.africinvest.utils.constants.DateFormatConstants;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ActivityOutlookDtoDeserializer extends JsonDeserializer<Date> {

  public static final int DATE_FORMAT_START_INDEX = 0;
  public static final int MAX_DATE_FORMAT_LENGTH = 10;

  @Override
  public Date deserialize(JsonParser arg0, DeserializationContext arg1)
      throws IOException, JsonProcessingException {
    String dateAsString = arg0.getValueAsString();
    SimpleDateFormat fmt = new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY);
    Date date = new Date();
    try {
      date = fmt.parse(dateAsString.substring(DATE_FORMAT_START_INDEX, MAX_DATE_FORMAT_LENGTH));
    } catch (ParseException e) {
      System.out.println(e.getMessage());
    }
    return date;
  }
}
