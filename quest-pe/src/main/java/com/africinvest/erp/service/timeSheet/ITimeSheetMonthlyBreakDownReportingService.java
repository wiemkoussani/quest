package com.africinvest.erp.service.timeSheet;

import com.africinvest.erp.dto.timesheet.ActivityMonthlyBreakDown;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;

import java.util.List;

public interface ITimeSheetMonthlyBreakDownReportingService {

  List<ActivityMonthlyBreakDown> getTotalActivityMonthlyBreakDown(TimeSheetReportingFilter filter);

  List<ActivityMonthlyBreakDown> getOtherActivitiesMonthlyBreakDown(
      TimeSheetReportingFilter filter);

  List<ActivityMonthlyBreakDown> getExistingPortfolioMonthlyBreakDown(
      TimeSheetReportingFilter filter);

  List<ActivityMonthlyBreakDown> getOngoingOpportunityMonthlyBreakDown(
      TimeSheetReportingFilter filter);

  List<ActivityMonthlyBreakDown> getActivitiesMonthlyBreakDownByCategory(
      TimeSheetReportingFilter filter,
      Long workCategoryId);
}
