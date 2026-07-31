package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.dashboard.DashboardLayoutDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DisplayConfigDto {

  String reportingType;
  DashboardLayoutDto dashboardLayout;
  private Long id;
}
