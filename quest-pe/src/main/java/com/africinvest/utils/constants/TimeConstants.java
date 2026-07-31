package com.africinvest.utils.constants;

import java.util.concurrent.TimeUnit;

public final class TimeConstants {

  public TimeConstants() {
  }

  public static final long MILLISECOND = 1L;
  public static final long SECOND = TimeUnit.SECONDS.toMillis(1);       // 1,000
  public static final long MINUTE = TimeUnit.MINUTES.toMillis(1);       // 60,000
  public static final long HOUR = TimeUnit.HOURS.toMillis(1);          // 3,600,000
  public static final long DAY = TimeUnit.DAYS.toMillis(1);            // 86,400,000
  public static final long WEEK = TimeUnit.DAYS.toMillis(7);           // 604,800,000


  public static final int PERSISTENT_COOKIE_MAX_AGE = 500000000;

  public static final int SECONDS_IN_YEAR = Math.toIntExact(TimeUnit.DAYS.toSeconds(365)); // 60 * 60 * 24 * 365

  public static final long FIVE_MINUTES_IN_MILLIS = TimeUnit.MINUTES.toMillis(5); // 5 * 60 * 1000 = 300,000
  public static final long FIFTEEN_MINUTES_IN_MILLIS = TimeUnit.MINUTES.toMillis(15); // 15 * 60 * 1000 = 900,000

  public static final int SHORT_TOKEN_MAX_VALUE = 1_000_000;

  public static final long MINUTE_IN_SECONDS = TimeUnit.MINUTES.toSeconds(1); // 60

  public static final long DAYS_IN_YEAR = 365;

  public static final long HUNDRED_DAY = 100;

  public static final long FIVE_DAYS = 5;
}
