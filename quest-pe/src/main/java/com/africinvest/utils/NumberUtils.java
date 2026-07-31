package com.africinvest.utils;

import java.util.Optional;

public class NumberUtils {

  public static double getDoubleOrZero(Double d) {
    return Optional.ofNullable(d).orElse(0d);
  }
}
