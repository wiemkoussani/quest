package com.africinvest.erp.service.Dashboard;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.dashboard.DashboardLayoutDto;
import com.africinvest.erp.dto.dashboard.DashboardLayoutIdNameDto;
import com.africinvest.erp.dto.dashboard.SelectedFilterDto;
import java.util.List;

public interface DashboardLayoutService {

  DashboardLayoutDto saveDashboardLayout(DashboardLayoutDto dashboardLayoutDto,
      AIUser currentAdmin);

  DashboardLayoutDto getDashboardLayoutById(AIUser currentAdmin, Long id);

  boolean deleteDashboardLayout(Long id);

  // InputStreamResource convertToPdfUsingPdfCrowd(List<String> items);

  List<DashboardLayoutIdNameDto> getDashboardsLayoutsIdNameList(AIUser currentAdmin);

  List<DashboardLayoutDto> getDashboardsLayoutsList(AIUser currentAdmin);


  SelectedFilterDto getSelectedFilterDto(Long id);

  DashboardLayoutDto updateDashboardLayout(DashboardLayoutDto dashboardLayoutDto);
}
