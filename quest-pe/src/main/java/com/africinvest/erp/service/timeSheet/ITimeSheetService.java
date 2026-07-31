package com.africinvest.erp.service.timeSheet;

import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import com.africinvest.erp.dto.timesheet.AnnualTimeSheetDto;
import com.africinvest.erp.dto.timesheet.DailyTimeSheetDto;
import com.africinvest.erp.dto.timesheet.MonthlyTimeSheetDto;
import java.util.List;

public interface ITimeSheetService {

  List<WorkCategoryDto> getWorkCategories();

  List<WorkCategoryDto> saveWorkCategories(List<WorkCategoryDto> workCategoryDtoList);

  void deleteWorkCategory(Long id);

  List<DailyTimeSheetDto> getDailyTimeSheetList(String month, int year, Long collaborator_id);

  List<DailyTimeSheetDto> getDailyTimeSheetToExport(java.sql.Date startDate, java.sql.Date endDate,
      Long collaborator_id);

  List<MonthlyTimeSheetDto> getMonthlyTimeSheet(String month, int year, Long collaborator_id);

  List<DailyTimeSheetDto> saveDailyTimeSheetList(List<DailyTimeSheetDto> dailyTimeSheetDtoList);

  MonthlyTimeSheetDto saveMonthlyTimeSheet(MonthlyTimeSheetDto monthlyTimeSheetDto);

  List<AnnualTimeSheetDto> getAnnualTimeSheet(int year, Long collaborator_id);

  AnnualTimeSheetDto saveAnnualTimeSheet(AnnualTimeSheetDto annualTimeSheetDto);


}
