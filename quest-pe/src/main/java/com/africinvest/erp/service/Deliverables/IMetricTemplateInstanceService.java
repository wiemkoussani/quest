package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deliverables.*;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IMetricTemplateInstanceService {

  ResultListWrapper<MetricTemplateInstanceDto> getPage(int page, SpecificationConfig specificationConfig, int itemsPerPage, String category,
      MetricsListFilterDto metricsListFilterDto);

  ResultListWrapper<MetricTemplateInstanceDto> getPageByCompany(Long companyId, int page,
      int itemsPerPage,
      String category, boolean atEntryPeriod, SpecificationConfig specificationConfig);

  void deleteMetricTemplateInstanceDto(Long id);

  MetricTemplateInstanceDto saveMetricTemplateInstance(
      MetricTemplateInstanceDto metricTemplateInstance);

  MetricTemplateInstanceDto updateMetricTemplateInstance(Long metricTemplateInstanceId,
      MetricTemplateInstanceDto metricTemplateInstanceToSave);


  boolean verifyExitingTemplateMetricInstance(MetricTemplateInstanceDto dto);


  List<String> getMetricCategoryNames();

  public List<MetricValueDto> extractVisibleMetricsByTemplate(String templateName);

  @Transactional
  void removeMetricTemplateInstanceByCategoryAndIdentifierAndCompanyId(Long companyId,
      String category, String identifier);


  List<ParameterDto> getMetricsCategories();

  ResultListWrapper<CompanyProfile> findProfileByCompany(Company company);

  void resolveConflicts(MetricConflictResolutionDto resolutionDto);

  List<DraggableCompanyMetric> fetchFinancialsMetrics(List<Long> companies,
      DatePeriodFilter datePeriodFilter,
      List<TemplateMetric> selectedMetrics);

  List<TemplateDto> checkExistMetricsTemplateInstancesAtEntry(Long companyId,
      List<TemplateDto> templates);

  List<MetricsPeriodSummary> getMetricsSummary(Long companyId, String category);

  List<MetricsPeriodSummary> getMetricsSummaryInv(Long companyId, String category);


  MetricTemplateInstanceDto findByCompanyAndTemplateAndPeriod(Long companyId, Long templateId,
      String identifier);

  void setPeriodMark(PeriodMarkRequest periodMarkRequest);


}
