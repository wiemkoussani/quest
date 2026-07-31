package com.africinvest.erp.service.impl.Dashboard;

import com.africinvest.erp.repository.dashboard.DashboardLayoutTemplateRepository;
import com.africinvest.erp.service.Dashboard.DashboardLayoutTemplateService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DashboardLayoutTemplateServiceImpl implements DashboardLayoutTemplateService {

  private DashboardLayoutTemplateRepository dashboardLayoutTemplateRepository;

  // @Override
  // public List<DashboardLayoutTemplateDto> getDashboardLayoutTemplates() {
  // List<DashboardLayoutTemplate> dashboardLayoutTemplates =
  // dashboardLayoutTemplateRepository.findAll();
  // dashboardLayoutTemplates.forEach(dashboardLayoutTemplate -> {
  // List<CustomGridsterItem> customGridsterItems =
  // dashboardLayoutTemplate.getCustomGridsterItems();
  // customGridsterItems.sort(Comparator.comparing(CustomGridsterItem::getY).thenComparing(CustomGridsterItem::getX));
  // });
  // List<DashboardLayoutTemplateDto> dashboardLayoutTemplateDtos = new
  // ArrayList<>();
  // dashboardLayoutTemplates.stream().map(DashboardLayoutTemplateDto::new).forEach(dashboardLayoutTemplateDtos::add);
  // return dashboardLayoutTemplateDtos;
  // }

}
