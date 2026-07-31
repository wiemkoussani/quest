package com.africinvest.erp.domain.mission;

import java.util.HashMap;
import java.util.Map;

public class ExpenseCalculator {

  // Define the currency conversion rates
  private static final Map<String, Double> CurrencyConversionRates = new HashMap<>();

  static {
    CurrencyConversionRates.put("EUR", 1.0);   // Euro to Euro (1:1)
    CurrencyConversionRates.put("USD", 0.92);
    CurrencyConversionRates.put("TND", 0.3);
    CurrencyConversionRates.put("MAD", 0.093);
    CurrencyConversionRates.put("DZD", 0.0067);
    CurrencyConversionRates.put("NGN", 0.0012);
    CurrencyConversionRates.put("KES", 0.0064);
    CurrencyConversionRates.put("DT", 0.3);
    CurrencyConversionRates.put("NAIRA", 0.0012);
    CurrencyConversionRates.put("XOF", 0.0015);
    CurrencyConversionRates.put("MZN", 0.014);
    CurrencyConversionRates.put("ZMW", 0.047);
    CurrencyConversionRates.put("RWF", 0.00077);
    CurrencyConversionRates.put("TZS", 0.00037);
    CurrencyConversionRates.put("UGX", 0.00025);
    CurrencyConversionRates.put("MGA", 0.0002);
    CurrencyConversionRates.put("GHS", 0.081);
    CurrencyConversionRates.put("EGP", 0.03);
    CurrencyConversionRates.put("FCFA", 0.0015);
    CurrencyConversionRates.put("GNF", 0.00011);
    CurrencyConversionRates.put("KMF", 0.002);
    CurrencyConversionRates.put("MUR", 0.02);
    CurrencyConversionRates.put("XAF", 0.0015);
    CurrencyConversionRates.put("MRU", 0.024);
  }

  public static double convertToEuro(double cost, String currencyCode) {
    if (CurrencyConversionRates.containsKey(currencyCode)) {
      double conversionRate = CurrencyConversionRates.get(currencyCode);
      return cost * conversionRate;
    } else {
      throw new IllegalArgumentException("Currency code not found: " + currencyCode);
    }
  }

}
