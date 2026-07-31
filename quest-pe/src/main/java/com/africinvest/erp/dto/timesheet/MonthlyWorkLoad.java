package com.africinvest.erp.dto.timesheet;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MonthlyWorkLoad {

  String month;
  double volume;
  int year;

  public MonthlyWorkLoad() {
  }

  public MonthlyWorkLoad(String month, double volume, int year) {
    this.month = month;
    this.volume = volume;
    this.year = year;
  }

  public void addVolume(double value) {
    this.volume += value;
  }
}
