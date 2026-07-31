package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.deliverables.MetricsPerYearDto;
import com.africinvest.erp.dto.fund.ReportingMetrics;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IReportingMetricsService {

  @Transactional
  ReportingMetrics getFilteredReportingMetrics(ReportingFilterDto filter)
      throws IllegalStatementException;

  @Transactional
  List<MetricsPerYearDto> getFilteredSectorsPerYearCalculation(ReportingFilterDto filter);

  @Transactional
  List<MetricsPerYearDto> getFilteredCountriesPerYearCalculation(ReportingFilterDto filter);

  @Transactional
  List<MetricsPerYearDto> getOperationTypeStatsPerYear(ReportingFilterDto filter);
}
