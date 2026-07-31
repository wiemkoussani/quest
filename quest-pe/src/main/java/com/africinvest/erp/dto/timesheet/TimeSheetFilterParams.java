package com.africinvest.erp.dto.timesheet;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TimeSheetFilterParams {

  List<ParameterDto> positions;
  List<AIUserDto> dealManagers;
  List<AIUserDto> associates;
  List<AIUserDto> analysts;
  List<AIUserDto> admins;

  public TimeSheetFilterParams(List<ParameterDto> positions, List<AIUserDto> dealManagers,
      List<AIUserDto> associates,
      List<AIUserDto> analysts, List<AIUserDto> admins) {
    this.positions = positions;
    this.dealManagers = dealManagers;
    this.associates = associates;
    this.analysts = analysts;
    this.admins = admins;
  }

  public TimeSheetFilterParams() {
  }
}
