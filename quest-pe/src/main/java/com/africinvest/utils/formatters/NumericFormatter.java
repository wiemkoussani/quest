package com.africinvest.utils.formatters;

public class NumericFormatter {

  public static final int NUMBER_OF_DECIMALS = 2;
  public static final int BASE_TEN = 10;

  public static float formatRateFloat(float rate) {

    return roundAsFloat(rate, NUMBER_OF_DECIMALS);
  }

  public static float formatRateFloat(double rate) {
    return roundAsFloat(rate, NUMBER_OF_DECIMALS);
  }

  public static double formatRateDouble(double rate) {
    return roundAsDouble(rate, NUMBER_OF_DECIMALS);
  }

  public static float formatMultipleFloat(double rate) {
    return roundAsFloat(rate, NUMBER_OF_DECIMALS);
  }

  public static double formatMultipleDouble(double rate) {
    return roundAsDouble(rate, NUMBER_OF_DECIMALS);
  }

  public static double formatAmount(double amount) {
    return Math.floor(amount);
  }

  public static double roundAsDouble(double value, int places) {
    if (places < 0) {
      throw new IllegalArgumentException();
    }

    long factor = (long) Math.pow(BASE_TEN, places);
    value = value * factor;
    long tmp = Math.round(value);
    return (double) tmp / factor;
  }

  public static float roundAsFloat(double value, int places) {
    if (places < 0) {
      throw new IllegalArgumentException();
    }

    long factor = (long) Math.pow(BASE_TEN, places);
    value = value * factor;
    long tmp = Math.round(value);
    return (float) tmp / factor;
  }
}
