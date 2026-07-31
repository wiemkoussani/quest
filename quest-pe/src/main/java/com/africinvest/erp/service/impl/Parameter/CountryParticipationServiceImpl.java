package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.LocationParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.FundPerformanceUsefulCollectionsWrapper;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.commons.EntityParticipationSimulationDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CountryParticipationTree;
import com.africinvest.erp.dto.parameter.CountryStatsDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Deal.IDealFilterService;
import com.africinvest.erp.service.Parameter.ICountryParticipationService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.ISectorAndCountryParticipationFilterService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CountryParticipationServiceImpl implements ICountryParticipationService {

  public static final float DEFAULT_PERCENTAGE_DENOMINATOR = 100f;
  private final IForexService forexService;

  private final IPortfolioPerformanceSimulator portfolioSimulator;

  private final ISectorAndCountryParticipationFilterService sectorAndCountryParticipationFilterService;
  private final LocationMapper locationMapper;
  private final ReportingMapInitService reportingMapInitService;
  private final IDealFilterService dealFilterService;

  private PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();

  @Override
  @Transactional
  public CountryParticipationTree constructCountryParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro) {
    Fund fund;
    double euroRateCoeff = 0;
    Currency currency = null;
    Company company;
    LocationDto locationDto;
    ReportingDistributionDto investmentValue = null;
    Map<String, Double> lastFxRates = new HashMap<>();
    double euroRate = 0d;

    Double partialInvestedAmount;
    Double investedAmount;
    Double totalInvestedAmount = 0d;

    CountryParticipationTree countryParticipationTree = new CountryParticipationTree();
    if (summingToEuro) {
      lastFxRates = forexService.getRecentRates(new Date());
      euroRate = lastFxRates.get("EUR");
    }
    for (FundCashflow cf : investorDealsCashflows) {
      company = cf.getCompany();
      if (summingToEuro) {
        fund = cf.getFund();
        currency = fund.getCurrency();
        euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      }
      for (LocationParticipation participation : company.getCountriesParticipationOfOperations()) {
        locationDto = locationMapper.locationToLocationDto(participation.getLocation());
        investedAmount = summingToEuro ? cf.getAmountInFcy() * euroRateCoeff : cf.getAmountInFcy();
        totalInvestedAmount += investedAmount;
        partialInvestedAmount = investedAmount * (participation.getPercent() / DEFAULT_PERCENTAGE_DENOMINATOR);
        investmentValue = new ReportingDistributionDto(locationDto.getName(),
            partialInvestedAmount);
        countryParticipationTree.insertNodeInTree(locationDto, investmentValue);
      }
    }
    countryParticipationTree.calculateAndSetTotalInvested();
    countryParticipationTree.calculateSectorTreePercentages();
    return countryParticipationTree;
  }

  @Override
  @Transactional
  public CountryParticipationTree constructFundCountryParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro) {
    Fund fund;
    double euroRateCoeff = 0d;
    Currency currency;
    Company company = null;
    LocationDto locationDto;
    ReportingDistributionDto investmentValue = null;
    Double investedAmount;
    Double totalInvestedAmount = 0d;
    double euroRate = 0d;
    Map<String, Double> lastFxRates = new HashMap<>();

    HashMap<LocationDto, ReportingDistributionDto> totalInvestmentsByCountry = new HashMap<>();
    CountryParticipationTree countryParticipationTree = null;
    if (summingToEuro) {
      lastFxRates = forexService.getRecentRates(new Date());
      euroRate = lastFxRates.get("EUR");
    }
    for (FundCashflow cf : investorDealsCashflows) {
      company = cf.getCompany();
      fund = cf.getFund();
      if (summingToEuro) {
        currency = fund.getCurrency();
        euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      }
      if (company.getFullAddress() != null && company.getFullAddress().getCountry() != null
          && isLocationNameNotNull(company.getFullAddress().getCountry())) {
        locationDto = locationMapper.locationToLocationDto((Location) Hibernate.unproxy(company.getFullAddress().getCountry()));
        investmentValue = totalInvestmentsByCountry.get(locationDto);
        investedAmount = summingToEuro ? cf.getAmountInFcy() * euroRateCoeff : cf.getAmountInFcy();
        totalInvestedAmount += investedAmount;
        if (investmentValue == null) {
          investmentValue = new ReportingDistributionDto(locationDto.getName(), investedAmount);
        } else {
          investmentValue.addToAmount(investedAmount);
        }
        totalInvestmentsByCountry.put(locationDto, investmentValue);
      }
    }
    countryParticipationTree = new CountryParticipationTree(totalInvestmentsByCountry,
        totalInvestedAmount);
    return countryParticipationTree;
  }

  private boolean isLocationNameNotNull(Location location) {
    if (location instanceof Region region) {
      return region.getName() != null || region.getGenericName() != null;
    }
    if (location instanceof SubRegion subRegion) {
      return subRegion.getName() != null || subRegion.getGenericName() != null;
    }
    if (location instanceof Country country) {
      return country.getName() != null || country.getGenericName() != null;
    }
    if (location instanceof Governorate governorate) {
      return governorate.getName() != null || governorate.getGenericName() != null;
    }
    if (location instanceof Delegation delegation) {
      return delegation.getName() != null || delegation.getGenericName() != null;
    }
    return false;
  }

  @Transactional
  public List<EntityParticipationOverallSimulationDto> constructCountryParticipationIRRTree(
      List<Deal> deals)
      throws IllegalStatementException {
    LocationDto locationDto;
    EntityParticipationOverallSimulationDto countryOverallSimulation = null;
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> totalCountrySimulationByCountry = new HashMap<>();
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> totalInvestmentsBySubRegion = null;
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> totalInvestmentsByRegion = null;

    double euroRateCoeff;
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");

    PortfolioPerformanceSimulation overallPerformance = new PortfolioPerformanceSimulation();
    for (Deal deal : deals) {
      PortfolioPerformanceSimulationIRR performanceIRR = portfolioSimulator.simulatePortfolioPerformance(
          deal,
          new Date(), 1, DataFetchModeEnum.EXISTING_DATA);
      PortfolioPerformanceSimulation performance = performanceIRR.getPortfolioPerformance();
      List<PartialCashflow> partialCashflows = performanceIRR.getAllPartialCashflows();
      for (LocationParticipation participation : deal.getCompany()
          .getCountriesParticipationOfOperations()) {
        locationDto = locationMapper.locationToLocationDto(participation.getLocation());
        countryOverallSimulation = totalCountrySimulationByCountry.get(locationDto);
        euroRateCoeff = euroRate / lastFxRates.get(performance.getFundCurrency().getName());
        overallPerformance.setTotalInvested(NumericFormatter.formatAmount(
            overallPerformance.getTotalInvested()
                + performance.getTotalInvested() * euroRateCoeff));
        overallPerformance.setUnrealizedDividendsAndInterests(
            NumericFormatter.formatAmount(overallPerformance.getUnrealizedDividendsAndInterests()
                + performance.getUnrealizedDividendsAndInterests() * euroRateCoeff));
        overallPerformance.setUnrealizedDividendsAndInterests(
            NumericFormatter.formatAmount(overallPerformance.getDividendsAndInterests()
                + performance.getDividendsAndInterests() * euroRateCoeff));
        overallPerformance
            .setRealizedProceeds(
                NumericFormatter.formatAmount(overallPerformance.getRealizedProceeds()
                    + (performance.getRealizedProceeds() + performance.getDividendsAndInterests()
                    + performance.getUnrealizedDividendsAndInterests()) * euroRateCoeff));
        overallPerformance.setFmv(NumericFormatter
            .formatAmount(overallPerformance.getFmv() + performance.getFmv() * euroRateCoeff));
        if (countryOverallSimulation == null) {
          EntityParticipationSimulationDto countrySimulation = new EntityParticipationSimulationDto(
              locationDto.getName(), partialCashflows, overallPerformance,
              participation.getPercent() / DEFAULT_PERCENTAGE_DENOMINATOR);
          countryOverallSimulation = new EntityParticipationOverallSimulationDto(
              locationDto.getName(),
              countrySimulation);
        } else {
          countryOverallSimulation.getEntityParticipationSimulationDto().addToSimulationWithCoef(
              partialCashflows, overallPerformance, participation.getPercent() / DEFAULT_PERCENTAGE_DENOMINATOR);

        }
        totalCountrySimulationByCountry.put(locationDto, countryOverallSimulation);
      }
    }
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> overallCountrySimulationByCountry = calculateOverallCountrySimulation(
        totalCountrySimulationByCountry);
    totalInvestmentsBySubRegion = buildNextLevelOfCountryParticipationSimulationTree(
        overallCountrySimulationByCountry);
    totalInvestmentsByRegion = buildNextLevelOfCountryParticipationSimulationTree(
        totalInvestmentsBySubRegion);

    return new ArrayList<>(
        totalInvestmentsByRegion.values());
  }

  @Transactional
  public HashMap<LocationDto, EntityParticipationOverallSimulationDto> calculateOverallCountrySimulation(
      HashMap<LocationDto, EntityParticipationOverallSimulationDto> countrySimulationsByCountry) {
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> overallCountrySimulationByCountry = new HashMap<>();
    for (Map.Entry<LocationDto, EntityParticipationOverallSimulationDto> entry : countrySimulationsByCountry
        .entrySet()) {
      EntityParticipationOverallSimulationDto overallCountrySimulation = new EntityParticipationOverallSimulationDto();
      EntityParticipationSimulationDto simulation = entry.getValue()
          .getEntityParticipationSimulationDto();
      FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
      usefulCollectionsWrapper.addAllToAllCashflows(simulation.getPartialCashflows());
      usefulCollectionsWrapper.sortAllCashflows(partialCashflowComparator);
      Double grossIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getAllCashflows());
      overallCountrySimulation.setGrossIrr(grossIrr);
      overallCountrySimulation.setOverallCostMultiple(NumericFormatter.formatMultipleFloat(
          ((simulation.getUnrealizedDividendsAndInterests() + simulation.getDividendsAndInterests()
              + simulation.getFmv() + simulation.getRealizedProceeds())
              / simulation.getTotalInvested())));
      overallCountrySimulation.setEntityParticipationSimulationDto(simulation);
      overallCountrySimulation.setName(entry.getKey().getName());
      overallCountrySimulation.setNodes(entry.getValue().getNodes());
      overallCountrySimulationByCountry.put(entry.getKey(), overallCountrySimulation);
    }
    return overallCountrySimulationByCountry;
  }

  @Transactional
  public HashMap<LocationDto, EntityParticipationOverallSimulationDto> buildNextLevelOfCountryParticipationSimulationTree(
      HashMap<LocationDto, EntityParticipationOverallSimulationDto> overallCountrySimulationByCountry) {
    HashMap<LocationDto, EntityParticipationOverallSimulationDto> nextLevelOfCountryParticipationTree = new HashMap<>();
    EntityParticipationOverallSimulationDto parentCountrySimulation = null;
    LocationDto locationDto;
    EntityParticipationOverallSimulationDto countrySimulation = null;
    for (Map.Entry<LocationDto, EntityParticipationOverallSimulationDto> entry : overallCountrySimulationByCountry
        .entrySet()) {
      locationDto = entry.getKey();
      countrySimulation = entry.getValue();
      parentCountrySimulation = nextLevelOfCountryParticipationTree.get(locationDto.getParent());

      if (parentCountrySimulation == null) {
        parentCountrySimulation = new EntityParticipationOverallSimulationDto(locationDto,
            countrySimulation.getGrossIrr(), countrySimulation.getOverallCostMultiple(),
            countrySimulation.getEntityParticipationSimulationDto());
        parentCountrySimulation.addToNodes(countrySimulation);
      } else {
        parentCountrySimulation.getEntityParticipationSimulationDto()
            .addToSimulation(countrySimulation.getEntityParticipationSimulationDto());
        parentCountrySimulation.addToNodes(countrySimulation);
      }
      nextLevelOfCountryParticipationTree.put(locationDto.getParent(), parentCountrySimulation);
      nextLevelOfCountryParticipationTree = calculateOverallCountrySimulation(
          nextLevelOfCountryParticipationTree);

    }
    return nextLevelOfCountryParticipationTree;
  }

  @Transactional
  @Override
  public List<CountryStatsDto> getStatsPerCountry(ReportingFilterDto filter)
      throws IllegalStatementException {
    HashMap<String, CountryStatsDto> countryToCountryStatsMap = new HashMap<>();
    HashMap<String, List<PartialCashflow>> countryToPartialCashflowsMap = new HashMap<>();
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    for (Deal deal : deals) {
      Company company = deal.getCompany();
      if (company.getFullAddress() != null && company.getFullAddress().getCountry() != null) {
        LocationDto country = locationMapper.locationToLocationDto(company.getFullAddress().getCountry());
        List<PartialCashflow> partialCashflows = sectorAndCountryParticipationFilterService.getPartialCashflowsPerDeal(
            deal);
        if (countryToCountryStatsMap.containsKey(country.getName())) {
          CountryStatsDto crm = countryToCountryStatsMap.get(country.getName());
          if (company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.IN_PORTFOLIO)) {
            crm.setNumberOfInPortfolioCompanies(crm.getNumberOfInPortfolioCompanies() + 1);
          } else {
            crm.setNumberOfExitedCompanies(crm.getNumberOfExitedCompanies() + 1);
          }
          countryToCountryStatsMap.put(country.getName(), crm);
          List<PartialCashflow> partialCashflowList = countryToPartialCashflowsMap.get(
              country.getName());
          partialCashflowList.addAll(partialCashflows);
          countryToPartialCashflowsMap.put(country.getName(), partialCashflowList);
        } else {
          CountryStatsDto crm;
          crm = new CountryStatsDto();
          if (Objects.nonNull(company.getDynamicCompanyStatus())) {
            if (company.getDynamicCompanyStatus().equals(CompanyStatusEnum.EXITED)) {
              crm.setNumberOfExitedCompanies(crm.getNumberOfExitedCompanies() + 1);
            } else if (company.getDynamicCompanyStatus().equals(CompanyStatusEnum.IN_PORTFOLIO)) {
              crm.setNumberOfInPortfolioCompanies(crm.getNumberOfInPortfolioCompanies() + 1);
            }
          }

          crm.setCountryName(country.getName());
          crm.setLat(country.getLatitude());
          crm.setLon(country.getLongitude());
          countryToCountryStatsMap.put(country.getName(), crm);
          countryToPartialCashflowsMap.put(country.getName(), partialCashflows);
        }

      }
      for (Map.Entry<String, List<PartialCashflow>> entry : countryToPartialCashflowsMap.entrySet()) {
        Double grossIrr = CalculationUtils.calculateIRR(entry.getValue());
        CountryStatsDto crm = countryToCountryStatsMap.get(entry.getKey());
        crm.setIrr(grossIrr);
        countryToCountryStatsMap.put(entry.getKey(), crm);
      }
    }
    return new ArrayList<>(countryToCountryStatsMap.values());
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getFilteredCountriesCalculation(ReportingFilterDto filter) {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    List<FundCashflow> totalFundCashflows = new ArrayList<>();
    for (Deal deal : deals) {
      Set<FundCashflow> fundCashflows = reportingMapInitService.getFundCashflowsMap()
          .get(deal.getId());
      if (fundCashflows != null) {
        totalFundCashflows.addAll(fundCashflows);
      }
    }
    if (!totalFundCashflows.isEmpty()) {
      CountryParticipationTree countryParticipationTree = constructCountryParticipationTree(
          totalFundCashflows, true);
      return new ArrayList<>(countryParticipationTree.getCountryParticipationTreeMap().values());
    } else {
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional
  public List<EntityParticipationOverallSimulationDto> getFilteredCountriesIRRCalculation(
      ReportingFilterDto filter)
      throws IllegalStatementException {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    return constructCountryParticipationIRRTree(
        deals);
  }

}
