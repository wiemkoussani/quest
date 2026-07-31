package com.africinvest.erp.service.timeSheet;

import com.africinvest.erp.dto.commons.PieChartData;
import com.africinvest.erp.dto.timesheet.TimeSheetFilterParams;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;

import java.util.List;

public interface ITimeSheetReportingService {

  List<PieChartData> getTotalActivityByPosition(TimeSheetReportingFilter filter);

  List<PieChartData> getActivitiesByPosition(TimeSheetReportingFilter filter, Long categoryId);

  List<PieChartData> getOtherActivitiesByPosition(TimeSheetReportingFilter filter);

  List<PieChartData> getExistingPortfolioByPosition(TimeSheetReportingFilter filter);

  List<PieChartData> getOngoingByPosition(TimeSheetReportingFilter filter);

  TimeSheetFilterParams getParams();
}
