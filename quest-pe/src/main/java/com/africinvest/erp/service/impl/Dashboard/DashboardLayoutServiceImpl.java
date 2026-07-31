package com.africinvest.erp.service.impl.Dashboard;

import com.africinvest.erp.converters.mappers.DashboardLayoutMapper;
import com.africinvest.erp.converters.mappers.SelectedFilterMapper;
import com.africinvest.erp.domain.dashboard.CustomGridsterComponent;
import com.africinvest.erp.domain.dashboard.DashboardLayout;
import com.africinvest.erp.domain.dashboard.FinancialChartsDefinition;
import com.africinvest.erp.domain.dashboard.ReportingFilter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.dashboard.DashboardLayoutDto;
import com.africinvest.erp.dto.dashboard.DashboardLayoutIdNameDto;
import com.africinvest.erp.dto.dashboard.SelectedFilterDto;
import com.africinvest.erp.repository.dashboard.DashboardLayoutRepository;
import com.africinvest.erp.repository.dashboard.FinancialChartsConfigurationRepository;
import com.africinvest.erp.repository.dashboard.FinancialDashboardMetricRepository;
import com.africinvest.erp.repository.dashboard.ReportingFilterRepository;
import com.africinvest.erp.service.Dashboard.DashboardLayoutService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import com.pdfcrowd.Pdfcrowd;

@Service
@RequiredArgsConstructor
public class DashboardLayoutServiceImpl implements DashboardLayoutService {

  private final DashboardLayoutRepository dashboardLayoutRepository;

  private final FinancialChartsConfigurationRepository financialChartsConfigurationRepository;

  private final FinancialDashboardMetricRepository financialDashboardMetricRepository;

  private final ReportingFilterRepository reportingFilterRepository;

  private final SelectedFilterMapper selectedFilterMapper;

  private final DashboardLayoutMapper dashboardLayoutMapper;

  @Override
  public List<DashboardLayoutDto> getDashboardsLayoutsList(AIUser currentAdmin) {
    List<DashboardLayout> dashboardsLayoutsList = dashboardLayoutRepository.findAllByAdminId(
        currentAdmin.getId());
    List<DashboardLayoutDto> dashboardsLayoutsDtosList = new ArrayList<>();
    for (DashboardLayout dl : dashboardsLayoutsList) {
      dashboardsLayoutsDtosList.add(dashboardLayoutMapper.dashboardLayoutToDashboardLayoutDto(dl));
    }
    return dashboardsLayoutsDtosList;
  }

  @Override
  public SelectedFilterDto getSelectedFilterDto(Long id) {
    DashboardLayout dashboardLayout = dashboardLayoutRepository.findById(id).orElse(null);
    return selectedFilterMapper.reportingFilterToSelectedFilterDto(
        dashboardLayout.getReportingFilter());
  }

  @Override
  @Transactional
  public DashboardLayoutDto updateDashboardLayout(DashboardLayoutDto dashboardLayoutDto) {
    DashboardLayout dashboardLayout = dashboardLayoutRepository.save(
        dashboardLayoutMapper.dashboardLayoutDtoToDashboardLayout(dashboardLayoutDto));
    return dashboardLayoutMapper.dashboardLayoutToDashboardLayoutDto(dashboardLayout);
  }


  @Override
  @Transactional
  public DashboardLayoutDto saveDashboardLayout(DashboardLayoutDto dashboardLayoutDto,
      AIUser admin) {
    dashboardLayoutDto.setAdminId(admin.getId());
    DashboardLayout dashboardLayout = dashboardLayoutMapper.dashboardLayoutDtoToDashboardLayout(
        dashboardLayoutDto);
    dashboardLayout.setLastModifiedDate(new Date());
    for (CustomGridsterComponent aCustomGridsterComponent : dashboardLayout.getGridsterComponents()) {
      if (aCustomGridsterComponent.getChartsDefinition() != null) {
        for (FinancialChartsDefinition aFinancialChartsDefinition : aCustomGridsterComponent.getChartsDefinition()) {
          financialDashboardMetricRepository.saveAll(aFinancialChartsDefinition.getMetrics());
        }
        financialChartsConfigurationRepository.saveAll(
            aCustomGridsterComponent.getChartsDefinition());
      }
    }
    dashboardLayout = dashboardLayoutRepository.save(dashboardLayout);
    return this.dashboardLayoutMapper.dashboardLayoutToDashboardLayoutDto(dashboardLayout);
  }

  @Override
  public List<DashboardLayoutIdNameDto> getDashboardsLayoutsIdNameList(AIUser currentAdmin) {
    return dashboardLayoutRepository.findAllIdNameByAdminId(currentAdmin.getId());
  }

  @Override
  public DashboardLayoutDto getDashboardLayoutById(AIUser currentAdmin, Long id) {
    DashboardLayout dashboardLayout = dashboardLayoutRepository.findByIdByIdAndAdminId(
        currentAdmin.getId(), id);
    return dashboardLayout != null ? this.dashboardLayoutMapper.dashboardLayoutToDashboardLayoutDto(
        dashboardLayout) : null;
  }

  @Override
  @Transactional
  public boolean deleteDashboardLayout(Long id) {
    DashboardLayout dashboardLayout = dashboardLayoutRepository.findById(id).orElseThrow();
    ReportingFilter reportingFilter = dashboardLayout.getReportingFilter();
    reportingFilterRepository.deleteById(reportingFilter.getId());
    dashboardLayoutRepository.deleteById(id);
    return true;
  }

}
