package com.africinvest.erp.dto.timesheet;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimeSheetReportingFilter {

  List<String> months;
  List<Long> collaboratorList;
  List<Long> positions;
  Integer year;

  public TimeSheetReportingFilter() {
  }

}
