package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.dashboard.CustomGridsterComponent;
import com.africinvest.erp.domain.dashboard.DashboardLayout;
import com.africinvest.erp.domain.dashboard.FinancialChartsDefinition;
import com.africinvest.erp.domain.dashboard.FinancialDashboardMetric;
import com.africinvest.erp.dto.dashboard.DashboardLayoutDto;
import com.africinvest.erp.dto.reporting.CustomGridsterComponentDto;
import com.africinvest.erp.dto.reporting.FinancialChartsDefinitionDto;
import com.africinvest.erp.dto.reporting.FinancialDashboardMetricDto;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {ReportingFilterMapper.class,
    DashboardMapper.class})

public interface DashboardLayoutMapper {


  @Mapping(target = "adminId", source = "admin.id")
  DashboardLayoutDto dashboardLayoutToDashboardLayoutDto(DashboardLayout dashboardLayout);


  @Mapping(target = "data", source = "chartsDefinition")
  CustomGridsterComponentDto customGridsterComponentToCustomGridsterComponentDto(
      CustomGridsterComponent customGridsterComponent);


  FinancialChartsDefinitionDto financialChartsDefinitionToFinancialChartsDefinitionDto(
      FinancialChartsDefinition financialChartsDefinition);


  @Mapping(target = "companyId", source = "company.id")
  @Mapping(target = "templateInstanceId", source = "templateInstance.id")
  @Mapping(target = "key", source = "metricKey")
  @Mapping(target = "companyName", source = "company.shortName")
  @Mapping(target = "templateName", source = "templateInstance.template.name")
  @Mapping(target = "metricName", source = "financialDashboardMetric", qualifiedByName = "getMetricNameFromFinancialDashboardMetric")
  FinancialDashboardMetricDto financialDashboardMetricToFinancialDashboardMetricDto(
      FinancialDashboardMetric financialDashboardMetric);

  @Named("getMetricNameFromFinancialDashboardMetric")
  default String getMetricNameFromFinancialDashboardMetric(
      FinancialDashboardMetric financialDashboardMetric) {
    JSONObject definition = new JSONObject(
        financialDashboardMetric.getTemplateInstance().getRepresentation());
    JSONArray array = definition.getJSONArray("components");
    for (int i = 0; i < array.length(); i++) {
      JSONArray componentList = array.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < componentList.length(); j++) {
        if (componentList.getJSONObject(j).getString("key")
            .equalsIgnoreCase(financialDashboardMetric.getMetricKey())) {
          return componentList.getJSONObject(j).getString("label");
        }
      }
    }
    return null;
  }


  @Mapping(target = "admin", source = "adminId", qualifiedByName = "getAdminFromAdminId")
  DashboardLayout dashboardLayoutDtoToDashboardLayout(DashboardLayoutDto dto);

}
