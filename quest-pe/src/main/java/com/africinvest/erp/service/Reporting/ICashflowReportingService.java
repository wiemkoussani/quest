package com.africinvest.erp.service.Reporting;

import com.africinvest.erp.dto.cashflow.CashflowDistributionStatsDto;
import com.africinvest.erp.dto.reporting.CashflowReportingFilterDto;
import java.util.List;

public interface ICashflowReportingService {

  List<CashflowDistributionStatsDto> getfilteredFundCashflowsDistributionByTransactionNature(
      CashflowReportingFilterDto filter);

  List<CashflowDistributionStatsDto> getfilteredCapitalCallAndDistDistributionByCashflowType(
      CashflowReportingFilterDto filter);
}
