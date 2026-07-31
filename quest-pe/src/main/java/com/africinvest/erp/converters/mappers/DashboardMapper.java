package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.dashboard.*;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.dashboard.*;
import com.africinvest.erp.dto.reporting.CustomGridsterComponentDto;
import com.africinvest.erp.dto.reporting.FinancialChartsDefinitionDto;
import com.africinvest.erp.dto.reporting.FinancialDashboardMetricDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deliverable.TemplateInstanceRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper(config = GlobalMapperConfig.class)
public abstract class DashboardMapper {

  @Autowired
  protected CompanyRepository companyRepository;

  @Autowired
  protected TemplateInstanceRepository templateInstanceRepository;


  public abstract DashboardStatisticDto dashboardStatisticToDashboardStaticDto(
      DashboardStatistic dashboardStatistic);


  public abstract DashboardPtfCompaniesDataDto dashboardPtfCompaniesDataToDashboardPtfCompaniesDataDto(
      DashboardPtfCompaniesData dashboard);


  public abstract DashboardLastPipelineChangesDto DashboardLastPipelineChangesToDashboardLastPipelineChangesDto(
      DashboardLastPipelineChanges pipeline);


  public abstract DashboardMapPipelineCompaniesDto dashboardMapPipelineCompaniesToDashboardMapPipelineCompaniesDto(
      DashboardMapPipelineCompanies map);


  public DashboardChartDto dashboardChartListToDashboardChartDto(
      List<DashboardChart> dashboardChart) {
    DashboardChartDto dashboardChartDto = new DashboardChartDto();
    if (dashboardChart != null && !dashboardChart.isEmpty()) {
      Map<Long, Double> grossIrrHistory = new HashMap<Long, Double>();
      Map<Long, Double> netIrrHistory = new HashMap<Long, Double>();
      Map<Long, Double> grossMultipleHistory = new HashMap<Long, Double>();
      Map<Long, Double> totalValueHistory = new HashMap<Long, Double>();
      Map<Long, Double> totalInvestedCapitalHistory = new HashMap<Long, Double>();
      Map<String, Double> distributedHistory = new HashMap<String, Double>();
      Map<String, Double> residualValueHistory = new HashMap<String, Double>();
      Map<String, Double> paidInHistory = new HashMap<String, Double>();
      Map<String, Double> tvpiHistory = new HashMap<String, Double>();

      for (DashboardChart chart : dashboardChart) {
        switch (chart.getType()) {
          case GROSS_IRR:
            grossIrrHistory.put(chart.getCreationDate().getTime(), chart.getValue());
            break;

          case NET_IRR:
            netIrrHistory.put(chart.getCreationDate().getTime(), chart.getValue());
            break;

          case TOTAL_INVESTED_CAPITAL:
            totalInvestedCapitalHistory.put(chart.getCreationDate().getTime(), chart.getValue());
            break;
          case TOTAL_VALUE:
            totalValueHistory.put(chart.getCreationDate().getTime(), chart.getValue());
            break;
          case GROSS_MULTIPLE:
            grossMultipleHistory.put(chart.getCreationDate().getTime(), chart.getValue());
            break;
          case PAID_IN:
            paidInHistory.put(chart.getFundName(), chart.getValue());
            break;
          case DISTRIBUTED:
            distributedHistory.put(chart.getFundName(), chart.getValue());
            break;
          case RESIDUAL_VALUE:
            residualValueHistory.put(chart.getFundName(), chart.getValue());
            break;
          case TVPI:
            tvpiHistory.put(chart.getFundName(), chart.getValue());
        }
      }
      dashboardChartDto.setGrossIrrHistory(grossIrrHistory);
      dashboardChartDto.setNetIrrHistory(netIrrHistory);
      dashboardChartDto.setTotalInvestedCapitalHistory(totalInvestedCapitalHistory);
      dashboardChartDto.setTotalValueHistory(totalValueHistory);
      dashboardChartDto.setGrossMultipleHistory(grossMultipleHistory);
      dashboardChartDto.setPaidInHistory(paidInHistory);
      dashboardChartDto.setDistributedHistory(distributedHistory);
      dashboardChartDto.setResidualValueHistory(residualValueHistory);
      dashboardChartDto.setTvpiHistory(tvpiHistory);
    }
    return dashboardChartDto;
  }


  @Mapping(target = "company", source = "companyId", qualifiedByName = "getCompanyById")
  @Mapping(target = "templateInstance", source = "templateInstanceId", qualifiedByName = "getTemplateInstanceById")
  @Mapping(target = "metricKey", source = "key")
  public abstract FinancialDashboardMetric financialDashboardMetricDtoToFinancialDashboardMetric(
      FinancialDashboardMetricDto dto);


  public abstract FinancialChartsDefinition financialChartsDefinitionDtoToFinancialChartsDefinition(
      FinancialChartsDefinitionDto dto);


  public abstract List<FinancialChartsDefinition> financialChartsDefinitionDtoListToFinancialChartsDefinitionList(
      List<FinancialChartsDefinitionDto> dtoList);


  @Mapping(target = "chartsDefinition", source = "data")
  public abstract CustomGridsterComponent customGridsterComponentDtoToCustomGridsterComponent(
      CustomGridsterComponentDto dto);


  @Mapping(target = "admin", source = "adminId", qualifiedByName = "getAdminFromAdminId")
  @Mapping(target = "reportingFilter", ignore = true)
  public abstract DashboardLayout dashboardLayoutDtoToDashboardLayout(DashboardLayoutDto dto);

  @Named("getCompanyById")
  protected Company getCompanyById(Long id) {
    return companyRepository.findById(id).orElse(null);
  }

  @Named("getTemplateInstanceById")
  protected TemplateInstance getTemplateInstanceById(Long id) {
    return templateInstanceRepository.findById(id).orElse(null);
  }

  @Named("getAdminFromAdminId")
  protected AIUser getAdminFromAdminId(Long id) {
    AIUser admin = new AIUser();
    admin.setId(id);
    return admin;
  }

}
