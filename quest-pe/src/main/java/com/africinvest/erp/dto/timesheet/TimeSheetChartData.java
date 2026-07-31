package com.africinvest.erp.dto.timesheet;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimeSheetChartData {

  List<ActivityMonthlyBreakDown> activityBreakDown;
  ActivityWorkLoad dealManagersWorkLoadBreakDown;
  ActivityWorkLoad associatesWorkLoadBreakDown;
  ActivityWorkLoad invDepWorkLoadBreakDown;

  public TimeSheetChartData() {
  }
}
