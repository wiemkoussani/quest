package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.exception.IllegalStatementException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ISectorAndCountryParticipationFilterService {

  public List<ReportingDistributionDto> getFilteredSectorsCalculation(ReportingFilterDto filter);


  List<EntityParticipationOverallSimulationDto> getFilteredSectorsIRRCalculation(
      ReportingFilterDto filter)
      throws IllegalStatementException;


  @Transactional
  List<PartialCashflow> getPartialCashflowsPerDeal(Deal deal) throws IllegalStatementException;
}
