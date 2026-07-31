package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.CommitmetReportingDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerFundMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerInvestorMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerInvestorStatusMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingPerStatusMetricsDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingReportingFilterDto;
import com.africinvest.erp.dto.investor.InvestorFundsOwnership;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import java.util.List;

public interface IFundRaisingReportingService {

  List<FundRaisingPerFundMetricsDto> getFilteredFundsMetrics(FundRaisingReportingFilterDto filter);

  List<FundRaisingPerInvestorMetricsDto> getFilteredInvestorsMetrics(
      FundRaisingReportingFilterDto filter);

  List<FundRaisingPerStatusMetricsDto> getFilteredStatusMetrics(
      FundRaisingReportingFilterDto filter);

  List<FundRaisingPerInvestorStatusMetricsDto> getFilteredInvestorStatusMetrics(
      FundRaisingReportingFilterDto filter);

  List<ReportingDistributionDto> getFundOwnershipByInvestorType(
      FundRaisingReportingFilterDto filter);

  List<InvestorFundsOwnership> getTopFundOwners(FundRaisingReportingFilterDto filter);

  List<ReportingDistributionPerStatusDto> getFundRaisingDistributionPerStatus(
      FundRaisingReportingFilterDto filter);

  List<CommitmetReportingDto> getInvestorCommitmentByFund(FundRaisingReportingFilterDto filter);

  List<CommitmetReportingDto> getFundCommitmentByInvestor(FundRaisingReportingFilterDto filter);
}
