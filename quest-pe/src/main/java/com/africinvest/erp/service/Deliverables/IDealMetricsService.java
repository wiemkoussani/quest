package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.dto.ai.AiInsightDTO;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deal.DealMetricsWithContextDto;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.security.Principal;
import java.util.List;
import java.util.Map;

public interface IDealMetricsService {

  @SuppressWarnings("Duplicates")
  DealMetrics getMetricsByCompany(Long companyId, String category, MetricFilterDto filter, QuestAppTypeEnum modeType);

  DealMetrics getMetricsByCompanyAndDeal(Long companyId, Long dealId, String category);

  Map<String, List<MetricValueDto>> getInvestPortalMetricsByCompany(Long companyId,
      String category,
      MetricFilterDto filter);

  Map<String, List<MetricValueDto>> getTaskMetricsByCompany(Long deliverableTaskInstanceId,
      String category,
      MetricFilterDto filter);

  /* return templates and scenarios only */ MetricFilterDto getFilterParameters(Long companyId, String category);

  AiInsightDTO analyseMetrics(DealMetrics dealMetrics, Long companyId, Principal principal);

  void enableDisableIdentifierByCompanyAndCategory(Long companyId, String category, String identifier);

  List<DealMetricsWithContextDto> getAllInPortfolioDealMetrics();
}
