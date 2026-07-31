package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.DeliverablePeriodTaskInstance;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.MetricConfigurationDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.UnselectedGroupDto;
import com.africinvest.erp.dto.deliverables.UnselectedMetricsDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ICompanyMetricUtilsService {

  ResultListWrapper<CompanyProfile> findProfileByCompany(Company company);

  Map<String, List<MetricValueDto>> getCompanyMetricsIfSortedFalse(
      MetricConfigurationDto companyMetricConfiguration, Integer numberOfColumns,
      Map<String, List<MetricValueDto>> map, List<Long> templateIds, List<String> identifiers, QuestAppTypeEnum modeType);

  Map<String, List<MetricValueDto>> deleteUnselectedItems(
      Map<String, List<MetricValueDto>> map,
      List<UnselectedMetricsDto> unselectedMetrics, List<UnselectedGroupDto> unselectedGroups);

  @SuppressWarnings("Duplicates")
  Map<String, List<MetricValueDto>> getCompanyMetricsIfSortedTrue(
      MetricConfigurationDto companyMetricConfiguration, Integer numberOfColumns,
      Map<String, List<MetricValueDto>> map, List<Long> templateIds, List<String> identifiers, QuestAppTypeEnum modeType);

  //GET METRICS BY COMPANY + DATE
  @SuppressWarnings("Duplicates")
  Map<String, List<MetricValueDto>> generateCompanyRelatedMetricsMap(
      List<MetricTemplateInstance> metricTemplateInstances,
      boolean adaptable, String visibilityField,
      QuestAppTypeEnum modeType, Date entreeDate, DealMetricInfoDto dealMetricInfo);

  Map<String, List<MetricValueDto>> generateCompanyRelatedMetricsMapFromPeriodTaskInstance(
      List<DeliverablePeriodTaskInstance> deliverablePeriodTaskInstances, boolean adaptable,
      String visibiltyField, Set<Long> templateIds);
}
