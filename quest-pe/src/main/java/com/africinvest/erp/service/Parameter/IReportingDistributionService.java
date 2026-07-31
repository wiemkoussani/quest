package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.cashflow.OperationTypeCashflowsDto;
import com.africinvest.erp.dto.reporting.ReportingCompaniesDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDealsDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public interface IReportingDistributionService {

  @Transactional
  List<ReportingDistributionDto> getOperationTypeStats(ReportingFilterDto filter);

  @Transactional
  List<ReportingDistributionDto> calculateStatPerOperationType(
      List<OperationTypeCashflowsDto> cashflowsByOperationType);

  @Transactional
  List<ReportingCompaniesDistributionDto> getCompaniesDistributionBySector(
      ReportingFilterDto filter);

  @Transactional
  List<ReportingCompaniesDistributionDto> getCompaniesDistributionByCountry(
      ReportingFilterDto filter);

  @Transactional
  List<ReportingDealsDistributionDto> getDealsDistributionBySector(ReportingFilterDto filter);

  @Transactional
  List<ReportingDealsDistributionDto> getDealsDistributionByCountry(ReportingFilterDto filter);

  List<ReportingDistributionPerStatusDto> getDealsDistributionPerStatus(ReportingFilterDto filter)
      throws WorkflowDefinitionNotFoundException;
}
