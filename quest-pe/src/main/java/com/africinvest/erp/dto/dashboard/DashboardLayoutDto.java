package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.dto.reporting.CustomGridsterComponentDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardLayoutDto {

  private Long id;
  private String name;
  private Date lastModifiedDate;
  private Long adminId;
  private List<CustomGridsterComponentDto> gridsterComponents;
  private int reportingType;
  private ReportingFilterDto reportingFilter;
  private String description;

  public DashboardLayoutDto() {
    this.gridsterComponents = new ArrayList<>();
  }
}

