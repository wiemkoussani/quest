package com.africinvest.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class DateUtils {

  public static final int MIDNIGHT_HOUR = 23;
  public static final int MIDNIGHT_MINUTES = 59;
  public static final int MIDNIGHT_SECONDS = 59;
  public static final int MIDNIGHT_MILLISECONDS = 999;
  public static final int LAST_DAY_OF_DECEMBER = 31;

  public static Date setTimeToZero(Date date) {
    // long currentDate = date.getTime();
    // long time = currentDate % (24 * 60 * 60 * 1000);
    // return new Date(currentDate - time);
    final GregorianCalendar gc = new GregorianCalendar();
    gc.setTime(date);
    gc.set(Calendar.HOUR_OF_DAY, 0);
    gc.set(Calendar.MINUTE, 0);
    gc.set(Calendar.SECOND, 0);
    gc.set(Calendar.MILLISECOND, 0);
    return gc.getTime();
  }

  public static Date setTimeToMidnight(Date date) {
    // long currentDate = date.getTime();
    // long time = currentDate % (24 * 60 * 60 * 1000);
    // return new Date(currentDate - time);
    final GregorianCalendar gc = new GregorianCalendar();
    gc.setTime(date);
    gc.set(Calendar.HOUR_OF_DAY, MIDNIGHT_HOUR);
    gc.set(Calendar.MINUTE, MIDNIGHT_MINUTES);
    gc.set(Calendar.SECOND, MIDNIGHT_SECONDS);
    gc.set(Calendar.MILLISECOND, MIDNIGHT_MILLISECONDS);
    return gc.getTime();
  }

  public static LocalDate convertToLocalDate(Date dateToConvert) {
    return dateToConvert.toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalDate();
  }

  public static Long returnTimeStampIfValidDate(Date date) {
    Long ts = null;
    if (date != null && date.getTime() > 0) {
      ts = date.getTime();
    }
    return ts;
  }

  public static Date getFirstDateOfYear(Date date) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    Calendar resultCalendar = Calendar.getInstance();
    resultCalendar.set(calendar.get(Calendar.YEAR), Calendar.JANUARY, 1);
    return DateUtils.setTimeToZero(resultCalendar.getTime());
  }

  public static Date addToDate(Date date, int years, int months, int days) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    Calendar resultCalendar = Calendar.getInstance();
    resultCalendar.set(calendar.get(Calendar.YEAR) + years, calendar.get(Calendar.MONTH) + months,
        calendar.get(Calendar.DATE) + days);
    return DateUtils.setTimeToZero(resultCalendar.getTime());
  }

  public static Date getLastDateOfYear(Date date) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(date);
    Calendar resultCalendar = Calendar.getInstance();
    resultCalendar.set(calendar.get(Calendar.YEAR), Calendar.DECEMBER, LAST_DAY_OF_DECEMBER);
    return DateUtils.setTimeToZero(resultCalendar.getTime());
  }
}
