package com.africinvest.erp.dto.timesheet;

import com.africinvest.erp.domain.timeSheet.WorkLoad;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyTimeSheetDto {

  List<WorkLoad> workLoadDistribution;
  List<WorkLoadDto> workLoadDistributionDto;
  private Long id;
  private Date date;
  private String month;
  private int year;
  private String dayOfTheWeek;
  private AIUserDto collaborator;

  public DailyTimeSheetDto() {
  }
}
