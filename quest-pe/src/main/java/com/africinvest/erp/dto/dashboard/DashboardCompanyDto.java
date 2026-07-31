package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.company.MeetingDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardCompanyDto {

  private CompanyNameDto company;

  private List<MeetingDto> meetings;

  public DashboardCompanyDto() {
    this.meetings = new ArrayList<MeetingDto>();
  }
}
