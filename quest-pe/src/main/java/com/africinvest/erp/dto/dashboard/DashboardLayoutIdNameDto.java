package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardLayout;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardLayoutIdNameDto {

  private Long id;
  private String name;

  public DashboardLayoutIdNameDto(DashboardLayout dashboardLayout) {
    id = dashboardLayout.getId();
    name = dashboardLayout.getName();
  }

  public DashboardLayoutIdNameDto() {
  }

  public DashboardLayoutIdNameDto(Long id, String name) {
    this.id = id;
    this.name = name;
  }
}
