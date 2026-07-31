package com.africinvest.erp.controller.reporting;

import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.deliverables.MetricsPerYearDto;
import com.africinvest.erp.dto.fund.ReportingMetrics;
import com.africinvest.erp.dto.parameter.CountryStatsDto;
import com.africinvest.erp.dto.reporting.*;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.service.Parameter.ICountryParticipationService;
import com.africinvest.erp.service.Parameter.IReportingDistributionService;
import com.africinvest.erp.service.Parameter.IReportingMetricsService;
import com.africinvest.erp.service.Parameter.ISectorAndCountryParticipationFilterService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/reporting")
public class DealReportingController {

  private final ISectorAndCountryParticipationFilterService sectorAndCountryParticipationService;
  private final ReportingMapInitService reportingMapInitService;
  private final IReportingDistributionService reportingDistributionService;
  private final IReportingMetricsService reportingMetricsService;
  private final ICountryParticipationService countryParticipationService;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @PostMapping(value = "/filter/sectors")
  public ResponseEntity<List<ReportingDistributionDto>> getFilteredSectorsCalculation(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        sectorAndCountryParticipationService.getFilteredSectorsCalculation(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/countries")
  public ResponseEntity<List<ReportingDistributionDto>> getFilteredCountriesCalculation(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        countryParticipationService.getFilteredCountriesCalculation(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter/irr-sector-simulation")
  public ResponseEntity<List<EntityParticipationOverallSimulationDto>> getFilteredSectorIRRCalculation(
      @RequestBody ReportingFilterDto filter) {
    ResponseEntity<List<EntityParticipationOverallSimulationDto>> sectorIrrSimulation;
    try {
      sectorIrrSimulation = new ResponseEntity<>(
          sectorAndCountryParticipationService.getFilteredSectorsIRRCalculation(filter),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      sectorIrrSimulation = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return sectorIrrSimulation;
  }

  @PostMapping(value = "/filter/irr-country-simulation")
  public ResponseEntity<List<EntityParticipationOverallSimulationDto>> getFilteredCountryIRRCalculation(
      @RequestBody ReportingFilterDto filter) {
    ResponseEntity<List<EntityParticipationOverallSimulationDto>> countryIrrSimulation;
    try {
      countryIrrSimulation = new ResponseEntity<>(
          countryParticipationService.getFilteredCountriesIRRCalculation(filter),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      countryIrrSimulation = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return countryIrrSimulation;
  }

  @PostMapping(value = "/initialize-data")
  public void initializeReportingData() {
    reportingMapInitService.initializeDataMaps();
  }

  @PostMapping("/filter/metrics")
  public ResponseEntity<ReportingMetrics> getFilteredReportingMetrics(
      @RequestBody ReportingFilterDto filter) {
    ResponseEntity<ReportingMetrics> reportingMetrics;
    try {
      reportingMetrics = new ResponseEntity(
          reportingMetricsService.getFilteredReportingMetrics(filter), HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      reportingMetrics = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return reportingMetrics;
  }

  @PostMapping("/country-stats")
  public ResponseEntity<List<CountryStatsDto>> getCountryMetrics(
      @RequestBody ReportingFilterDto filter) {
    ResponseEntity<List<CountryStatsDto>> countryStats;
    try {
      countryStats = new ResponseEntity(countryParticipationService.getStatsPerCountry(filter),
          HttpStatus.OK);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      countryStats = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return countryStats;

  }

  @PostMapping(value = "/filter/operation-type-stats")
  public ResponseEntity<List<ReportingDistributionDto>> getFilteredOperationTypeStats(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingDistributionService.getOperationTypeStats(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/sectors-per-year")
  public ResponseEntity<List<MetricsPerYearDto>> getFilteredSectorsPerYearCalculation(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingMetricsService.getFilteredSectorsPerYearCalculation(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/countries-per-year")
  public ResponseEntity<List<MetricsPerYearDto>> getFilteredCountriesPerYearCalculation(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingMetricsService.getFilteredCountriesPerYearCalculation(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/operation-type-per-year")
  public ResponseEntity<List<MetricsPerYearDto>> getFilteredOperationTypePerYear(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingMetricsService.getOperationTypeStatsPerYear(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/companies-per-sector-distribution")
  public ResponseEntity<List<ReportingCompaniesDistributionDto>> getFilteredCompaniesPerSectorDistribution(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingDistributionService.getCompaniesDistributionBySector(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/companies-per-country-distribution")
  public ResponseEntity<List<ReportingCompaniesDistributionDto>> getFilteredCompaniesPerCountryDistribution(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingDistributionService.getCompaniesDistributionByCountry(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/deals-per-sector-distribution")
  public ResponseEntity<List<ReportingDealsDistributionDto>> getFilteredDealsPerSectorDistribution(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingDistributionService.getDealsDistributionBySector(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/deals-per-country-distribution")
  public ResponseEntity<List<ReportingDealsDistributionDto>> getFilteredDealsPerCountryDistribution(
      @RequestBody ReportingFilterDto filter) {
    return new ResponseEntity<>(
        reportingDistributionService.getDealsDistributionByCountry(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/filter/deals-per-status")
  public ResponseEntity<List<ReportingDistributionPerStatusDto>> getFilteredDealsPerStatus(
      @RequestBody ReportingFilterDto filter) throws WorkflowDefinitionNotFoundException {
    return new ResponseEntity<>(
        reportingDistributionService.getDealsDistributionPerStatus(filter), HttpStatus.OK);
  }
}
