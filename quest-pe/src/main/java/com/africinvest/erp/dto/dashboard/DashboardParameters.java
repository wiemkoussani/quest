package com.africinvest.erp.dto.dashboard;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardParameters {

  private List<DashboardSectorDto> sectors;
}
