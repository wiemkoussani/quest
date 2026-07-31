package com.africinvest.erp.dto.timesheet;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityMonthlyBreakDown {

  String activity;
  List<MonthlyWorkLoad> monthlyWorkLoadBreakDown;

  public ActivityMonthlyBreakDown() {
  }

  public ActivityMonthlyBreakDown(String activity) {
    this.activity = activity;
    this.monthlyWorkLoadBreakDown = new ArrayList<>();
  }

  public ActivityMonthlyBreakDown(String activity, List<MonthlyWorkLoad> monthlyWorkLoadBreakDown) {
    this.activity = activity;
    this.monthlyWorkLoadBreakDown = monthlyWorkLoadBreakDown;
  }
}
