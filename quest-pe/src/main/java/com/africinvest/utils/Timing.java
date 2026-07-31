package com.africinvest.utils;

public class Timing {

  public static long time = 0;

  public static final float SECONDS_TO_MILLISECONDS_QUOTIENT = 1000f;

  public static void init() {
    time = System.currentTimeMillis();
  }

  public static void getTime() {
    time = System.currentTimeMillis() - time;
    System.out.println("======================================================");
    System.out.println("======================================================");
    System.out.println("ELAPSED TIME : " + time / SECONDS_TO_MILLISECONDS_QUOTIENT);
    System.out.println("======================================================");
    System.out.println("======================================================");
    time = System.currentTimeMillis();
  }

}
