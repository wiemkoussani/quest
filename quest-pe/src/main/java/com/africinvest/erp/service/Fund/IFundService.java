package com.africinvest.erp.service.Fund;

import com.africinvest.erp.agentic.model.fund.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.TaskValidatedException;
import com.africinvest.erp.exception.UnrequiredDeleteValidationException;
import com.africinvest.erp.exception.UserNotFoundException;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jakarta.annotation.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IFundService {

  @Transactional
  void updateFundDates(Fund fund);

  List<FundNameDto> getFundList(String searchTerm);

  /**
   *
   * @return List of available funds
   */
  List<Fund> getFundForModel(@Nullable FundFilterCriteriaDto filter);

  List<String> getAvailableCountries();

  /**
   *
   * @return List of available fund names
   */
  List<String> getFundNamesForModel();

  /**
   * Verify if the current user can access a fund by its ID.
   * Access rights are checked based on the user's permissions.
   * 
   * @param fundId the fund ID to check access for
   * @return true if the user has access to the fund, false otherwise
   */
  boolean canAccessFund(Long fundId);

  FundParametersDto getFundParameters();

  Set<AfricinvestEntityDto> getFundsByAssignedUsers(List<Long> userIds);

  FundDto saveFund(FundDto fund);

  FundDto getFundById(Long fundId, Integer revisionNumber);


  ResultListWrapper<FundGridDto> getFundPage(PageRequest page,
      SpecificationConfig specificationConfig,
      Long calculationDate);

  void deleteFund(Long id);

  FundCompaniesMetricsDto getFundCompaniesMetricsByFundId(Long fundId, Date date, int fcy);

  @Transactional
  List<FundNameDto> getFundListNoAccessRights(String searchTerm);

  List<ReportingDistributionPerStatusDto> getFundsPerStatus();


  List<String> getAllFundShortNames();
  List<Long> findFundIdsByShortNames(List<String> shortNames);
  Optional<Long> findFundIdByShortName(String shortName);

  void createDeleteManualTask(Long fundId)
      throws UserNotFoundException, TaskValidatedException, UnrequiredDeleteValidationException;

  @Transactional
  ResultListWrapper<FundGridDto> getAllFunds(
      SpecificationConfig specificationConfig, Long calculationDate);

  @Transactional
  List<Fund> getAllAccessibleFunds();

  List<Fund> geAllFunds();

  ResultListWrapper<FundGridDto> calculateFundGrid(
      List<Fund> funds, Long count, Date calculationDate, boolean noThreads);

  Fund findFundFromRepository(Long fundId, Integer revisionNumber);

  AfricinvestEntityDto getSummaryOfundById(Long fundId);

    Date getFundConstitutionDate(Long fundId, List<CapitalCallAndDist> capitalCallList);

  @Transactional
  void initilizeFundListDates();

  void updateFundLatestRatios(ResultListWrapper<FundGridDto> gridDtoList, Long calculationDate);

  // ==================== Fund Comparison Helpers ====================
  
  /**
   * Build comprehensive fund comparison object combining details, metrics, and global analysis.
   */
  FundComparisonModelDTO buildFundComparison(FundDto fund1, FundDto fund2,
                                             FundCompaniesMetricsDto metrics1,
                                             FundCompaniesMetricsDto metrics2,
                                             String fundName1, String fundName2);

  /**
   * Build details comparison between two funds.
   */
  DetailsComparison buildDetailsComparison(FundDto fund1, FundDto fund2, String fundName1, String fundName2);

  /**
   * Build metrics comparison between two funds.
   */
  MetricsComparison buildMetricsComparison(FundCompaniesMetricsDto metrics1,
                                           FundCompaniesMetricsDto metrics2,
                                           String fundName1, String fundName2);

  /**
   * Build global comparison and strategic analysis.
   */
  GlobalComparison buildGlobalComparison(DetailsComparison details,
                                         MetricsComparison metrics);

  /**
   * Build size comparison text.
   */
  String buildSizeComparison(DetailsComparison details,
                             MetricsComparison metrics);

  /**
   * Build portfolio maturity comparison text.
   */
  String buildPortfolioMaturityComparison(MetricsComparison metrics);

  /**
   * Build investment activity comparison text.
   */
  String buildInvestmentActivityComparison(MetricsComparison metrics);

  /**
   * Build capital efficiency comparison text.
   */
  String buildCapitalEfficiencyComparison(MetricsComparison metrics);

  /**
   * Build risk profile comparison text.
   */
  String buildRiskProfileComparison(DetailsComparison details);

  /**
   * Build strategic focus comparison text.
   */
  String buildStrategicFocusComparison(DetailsComparison details);

  /**
   * Build fund strengths text.
   */
  String buildFundStrengths(DetailsComparison details,
                            MetricsComparison metrics,
                            boolean isFund1);

  /**
   * Build recommendations text.
   */
  String buildRecommendations(MetricsComparison metrics,
                              DetailsComparison details);

  /**
   * Build overall assessment text.
   */
  String buildOverallAssessment(MetricsComparison metrics,
                                DetailsComparison details);

  // ==================== Utility Helpers ====================

  /**
   * Format a date to yyyy-MM-dd string format.
   */
  String formatDate(Date date);

  /**
   * Build region string from location list.
   */
  String buildRegionString(List<LocationDto> locations);

  /**
   * Get region string with fallback to repository if DTO regions are empty.
   */
  String getRegionStringWithFallback(List<LocationDto> dtoLocations, Long fundId);

  /**
   * Get fund ID from fund name.
   */
  Long getFundIdFromName(String fundName);

  /**
   * Filter funds using the service layer (DTOs) when region filtering is needed.
   */
  List<String> filterFundsByRegionUsingDTOs(FundFilterCriteriaDto filterCriteria);

  /**
   * Check if any of the fund's regions match the filter criteria.
   */
  boolean matchesRegionFilter(List<String> fundRegionNames, List<String> regionFilters);

  /**
   * Check if a value matches any string in a list (case-insensitive).
   */
  boolean matchesStringList(String value, List<String> filters);

  /**
   * Get the fund status value from either fundStatus or fundStatusParameter.
   */
  String getFundStatusValue(FundDto fund);

  /**
   * Retrieve alerts for a fund by name with optional type filtering.
   *
   * @param fundName  the name of the fund
   * @param alertType "all", "upComing", or "past"
   * @return list of AlertDtos matching the fund and type
   */
  List<com.africinvest.erp.dto.company.AlertDto> getAlertsForFund(String fundName, String alertType);

  @Transactional(readOnly = true)
  List<ValuationHistoryDto> getValuationHistoryDtos(Long fundId);
}
