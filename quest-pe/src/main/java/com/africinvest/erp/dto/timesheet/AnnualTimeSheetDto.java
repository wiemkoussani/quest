package com.africinvest.erp.dto.timesheet;

import com.africinvest.erp.domain.timeSheet.WorkLoad;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnnualTimeSheetDto {

  List<WorkLoad> workLoadDistribution;
  List<WorkLoadDto> workLoadDistributionDto;
  private Long id;
  private int year;
  private AIUserDto collaborator;

  public AnnualTimeSheetDto() {

  }
}
