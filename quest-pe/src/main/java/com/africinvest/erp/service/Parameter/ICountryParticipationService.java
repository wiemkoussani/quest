package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.parameter.CountryParticipationTree;
import com.africinvest.erp.dto.parameter.CountryStatsDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.exception.IllegalStatementException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ICountryParticipationService {

  @Transactional
  CountryParticipationTree constructCountryParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro);

  @Transactional
  CountryParticipationTree constructFundCountryParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro);

  @Transactional
  List<CountryStatsDto> getStatsPerCountry(ReportingFilterDto filter)
      throws IllegalStatementException;

  @Transactional
  List<ReportingDistributionDto> getFilteredCountriesCalculation(ReportingFilterDto filter);

  @Transactional
  List<EntityParticipationOverallSimulationDto> getFilteredCountriesIRRCalculation(
      ReportingFilterDto filter)
      throws IllegalStatementException;
}
