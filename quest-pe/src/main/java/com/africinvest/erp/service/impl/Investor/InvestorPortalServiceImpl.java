package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.fund.FundPerformanceSimulationDto;
import com.africinvest.erp.dto.investor.InvestorMetrics;
import com.africinvest.erp.dto.investor.InvestorPortalCompanyDto;
import com.africinvest.erp.dto.parameter.CountryParticipationTree;
import com.africinvest.erp.dto.parameter.SectorParticipationTree;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import com.africinvest.erp.service.Parameter.ICountryParticipationService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.ISectorParticipationService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.impl.Fund.FundPerformanceTask;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.formatters.NumericFormatter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestorPortalServiceImpl implements IInvestorPortalService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DealRepository dealRepository;
  private final InvestorPortalSession sessionBean;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final FundCashflowRepository fundCashflowRepo;
  private final FundRepository fundRepository;
  private final IForexService forexService;
  private final IFundPerformanceSimulator fundSimulator;
  private final IPortfolioService portfolioService;
  private final ICountryParticipationService countryParticipationService;
  private final ISectorParticipationService sectorParticipationService;
  private final PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();
  private final IWorkflowService workflowService;
  private final CompanyMapper companyMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final IFundPerformanceService fundPerformanceService;

  @Override
  @Transactional
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getPortfolioByInvestor(
      int pageNumber,
      Date calculationDate, int lfcy, int itemPerPage, Long... invsId) throws IllegalStatementException {
    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    Page<Deal> pageDeals = portfolioService.findPortfolioByInvestor(investorId, pageNumber,
        itemPerPage);

    List<DealPortfolioWithPerformanceSimulationDto> dealDto = new ArrayList<>();
    for (Deal deal : pageDeals.getContent()) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = dealOverviewMapper.dealToDealPortfolioWithPerformanceSimulationDto(
          deal);
      PortfolioPerformanceSimulation performance = portfolioSimulator
          .simulatePortfolioPerformance(deal, calculationDate, lfcy, DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      dealPortfolio.setPortfolioSimulation(performance);
      dealDto.add(dealPortfolio);
    }
    return new ResultListWrapper<>(
        pageDeals.getTotalElements(), dealDto);
  }

  @Override
  @Transactional
  public InvestorPortalCompanyDto getDealCompany(Long dealId)
      throws CompanyNotFoundException, DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        return companyMapper.companyToInvestorPortalCompanyDetailsDto(deal.getCompany());
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getOverallCountryPercentage(Long... invsId) {

    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    List<FundCashflow> investorDealsCashflows = fundCashflowRepo.findInvestmentCashflowByInvestorId(
        investorId);
    CountryParticipationTree totalInvestmentsBySector = countryParticipationService
        .constructCountryParticipationTree(investorDealsCashflows, true);
    return new ArrayList<>(totalInvestmentsBySector.getCountryParticipationTreeMap().values());
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getCountryPercentage(Long... invsId) {
    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    List<FundCashflow> filteredFundCashflows = getFundCashflowsByInvestorAndClosingDateBeforeCurrentDate(investorId);
    CountryParticipationTree totalInvestmentsByCountry = countryParticipationService
        .constructFundCountryParticipationTree(filteredFundCashflows, true);
    return new ArrayList<>(totalInvestmentsByCountry.getCountryParticipationTreeMap().values());
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getCountryPercentageByFundId(Long fundId,
      Date calculationDate) {
    List<FundCashflow> fundCashflows = fundCashflowRepo.findInvestmentCashflowByFundIdAndDateBefore(
        fundId, calculationDate);
    CountryParticipationTree totalInvestmentsBySector = countryParticipationService
        .constructCountryParticipationTree(fundCashflows, false);
    if (totalInvestmentsBySector != null) {
      return new ArrayList<>(totalInvestmentsBySector.getCountryParticipationTreeMap().values());
    } else {
      return new ArrayList<>();
    }

  }


  @Override
  @Transactional
  public List<ReportingDistributionDto> getCountryRegionPercentageByFundId(Long fundId,
      Date calculationDate, Long... investorId) {
    List<FundCashflow> fundCashflows = fundCashflowRepo.findInvestmentCashflowByFundIdAndDateBefore(
        fundId, getCutOffDate(investorId));
    CountryParticipationTree totalInvestmentsByCountry = countryParticipationService
        .constructFundCountryParticipationTree(fundCashflows, false);
    if (totalInvestmentsByCountry != null) {
      return new ArrayList<>(totalInvestmentsByCountry.getCountryParticipationTreeMap().values());
    } else {
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getSectorPercentageByFundId(Long fundId,
      Date calculationDate) {
    List<FundCashflow> fundCashflows = fundCashflowRepo.findInvestmentCashflowByFundIdAndDateBefore(
        fundId, calculationDate);
    SectorParticipationTree totalInvestmentsBySector = sectorParticipationService
        .constructSectorParticipationTree(fundCashflows, false);
    return new ArrayList<>(totalInvestmentsBySector.getSectorParticipationTreeMap().values());
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getOverallSectorPercentage(Long... invsId) {
    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    List<FundCashflow> filteredFundCashfows = getFundCashflowsByInvestorAndClosingDateBeforeCurrentDate(investorId);
    SectorParticipationTree totalInvestmentsBySector = sectorParticipationService
        .constructSectorParticipationTree(filteredFundCashfows, true);
    return new ArrayList<>(totalInvestmentsBySector.getSectorParticipationTreeMap().values());
  }

  private List<FundCashflow> getFundCashflowsByInvestorAndClosingDateBeforeCurrentDate(Long investorId) {
    List<FundCashflow> investorDealsCashflows = fundCashflowRepo.findInvestmentCashflowByInvestorIdAndDateBefore(
        investorId, getCutOffDate(investorId));
    Set<Fund> funds = fundPerformanceService.getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(investorId);
    List<Long> fundIds = funds.stream().map(Fund::getId).toList();
    return investorDealsCashflows.stream()
        .filter(investorDealCashflow -> fundIds.contains(investorDealCashflow.getFund().getId()))
        .toList();
  }

  @Override
  @Transactional
  public InvestorMetrics getCompaniesMetrics(int pageNumber, int itemPerPage) {
    Investor investor = sessionBean.getActiveInvestor();
    Long investorId = investor.getId();
    List<Fund> funds = fundRepository.findFundsByInvestor(investorId);
    Company company;
    String companyName;
    List<String> companyList = new ArrayList<String>();
    int companiesNumber = 0;
    int exitedCompaniesNumber = 0;
    int currentCompaniesNumber = 0;

    for (Fund fund : funds) {
      List<Deal> deals = portfolioService.findPortfolioByFundId(fund.getId());
      for (Deal deal : deals) {
        company = deal.getCompany();
        companyName = company.getShortName();
        if (!companyList.contains(companyName)) {
          companyList.add(companyName);
          companiesNumber += 1;
          switch (company.getDynamicCompanyStatus().toString()) {
            case "IN_PORTFOLIO":
              currentCompaniesNumber += 1;
              break;

            case "EXITED":
              exitedCompaniesNumber += 1;
              break;

            default:
              break;
          }

        }

      }

    }
    InvestorMetrics companiesMetrics = new InvestorMetrics();
    companiesMetrics.setCompaniesNumber(companiesNumber);
    companiesMetrics.setCurrentCompaniesNumber(currentCompaniesNumber);
    companiesMetrics.setExitedCompaniesNumber(exitedCompaniesNumber);
    return companiesMetrics;
  }

  @Override
  @Transactional
  public InvestorMetrics getInvestorMetrics(Long... invsId) throws IllegalStatementException {
    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    Date cutOffDate = getCutOffDate(invsId);
    PortfolioPerformanceSimulation overallPerformance = new PortfolioPerformanceSimulation();
    double euroRateCoeff = 1d;
    double totalInvested = 0d;
    double costOfExited = 0d;
    double unrealizedDividendsAndInterests = 0d;
    double realizedDividendsAndInterests = 0d;
    double realizedProceeds = 0d;
    double fmv = 0d;
    List<Deal> deals = portfolioService.findPortfolioByInvestor(investorId);
    List<DealPortfolioWithPerformanceSimulationDto> dealPerformanceList = new ArrayList<>();
    for (Deal deal : deals) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = dealOverviewMapper.dealToDealPortfolioWithPerformanceSimulationDto(
          deal);
      PortfolioPerformanceSimulation simulation = portfolioSimulator
          .simulatePortfolioPerformance(deal, cutOffDate, 1, DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      dealPortfolio.setPortfolioSimulation(simulation);
      dealPerformanceList.add(dealPortfolio);
    }

    boolean isAllDealsHavingSameCurrencyEur = dealPerformanceList.stream().map(
            DealPortfolioWithPerformanceSimulationDto::getForeignCurrency).
        distinct().allMatch(c -> c.getName().equals("EUR"));
    Map<String, Double> lastFxRates = forexService.getRecentRates(cutOffDate);
    for (DealPortfolioWithPerformanceSimulationDto dealPerformance : dealPerformanceList) {
      PortfolioPerformanceSimulation simulation = dealPerformance.getPortfolioSimulation();
      if (!isAllDealsHavingSameCurrencyEur && lastFxRates.get("EUR") != null) {
        double euroRate = lastFxRates.get("EUR");
        euroRateCoeff = euroRate / lastFxRates.get(dealPerformance.getForeignCurrency().getName());
      }

      totalInvested += simulation.getTotalInvested() * euroRateCoeff;
      costOfExited += simulation.getCostOfExited() * euroRateCoeff;
      unrealizedDividendsAndInterests +=
          simulation.getUnrealizedDividendsAndInterests() * euroRateCoeff;
      realizedDividendsAndInterests += simulation.getDividendsAndInterests() * euroRateCoeff;
      realizedProceeds += simulation.getRealizedProceeds() * euroRateCoeff;
      fmv += simulation.getFmv() * euroRateCoeff;
    }
    overallPerformance.setTotalInvested(totalInvested);
    overallPerformance.setCostOfExited(costOfExited);
    overallPerformance.setUnrealizedDividendsAndInterests(unrealizedDividendsAndInterests);
    overallPerformance.setDividendsAndInterests(realizedDividendsAndInterests);
    overallPerformance.setRealizedProceeds(realizedProceeds + realizedDividendsAndInterests);
    overallPerformance.setFmv(fmv);

    float unrealizedCostOfMultiple = NumericFormatter.formatMultipleFloat(
        ((overallPerformance.getRealizedProceeds() + overallPerformance.getDividendsAndInterests())
            / overallPerformance.getCostOfExited()));
    overallPerformance.setUnrealizedCostMultiple(unrealizedCostOfMultiple);
    float overallCostMultiple = NumericFormatter.formatMultipleFloat(
        (realizedProceeds + realizedDividendsAndInterests +
            fmv + unrealizedDividendsAndInterests) / totalInvested);
    overallPerformance.setOverallCostMultiple(overallCostMultiple);
    double overallCapitalGain =
        realizedProceeds + realizedDividendsAndInterests + fmv + unrealizedDividendsAndInterests
            - totalInvested;
    overallPerformance.setOverallCapitalGain(overallCapitalGain);
    float realizedCostMultiple = NumericFormatter.formatMultipleFloat(
        (realizedProceeds + realizedDividendsAndInterests) / costOfExited);
    InvestorMetrics metrics = new InvestorMetrics(overallPerformance);
    String investorName = africinvestEntitySummaryRepository.findById(investorId).get().getName();
    metrics.setInvestorName(investorName);

    List<Deal> dealsInPortfolioByInvestor = dealRepository.findAllPortfoliosByInvestor(workflowService.getAllPortfolioStatus(),
        investorId);
    List<Deal> dealsExited = dealRepository.findAllPortfoliosByInvestor(workflowService.getAllExitedStatus(), investorId);

    Set<Deal> uniqueDeals = new HashSet<>(dealsInPortfolioByInvestor);
    uniqueDeals.addAll(dealsExited);

    metrics.setCurrentCompaniesNumber(dealsInPortfolioByInvestor.size());
    metrics.setExitedCompaniesNumber(dealsExited.size());
    metrics.setCompaniesNumber(uniqueDeals.size());
    metrics.setGrossMultipleOfExits(realizedCostMultiple);
    return metrics;
  }


  @Override
  public ResultListWrapper<FundNameDto> getFundsByInvestor() {
    Long investorId = sessionBean.getActiveInvestor().getId();
    Set<Fund> funds = fundPerformanceService.getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(investorId);
    List<FundNameDto> fundDtoList = new ArrayList<>();
    for (Fund fund : funds) {
      FundNameDto fundPortfolio = new FundNameDto();
      fundPortfolio.setId(fund.getId());
      fundPortfolio.setName(fund.getName());
      fundPortfolio.setShortName(fund.getShortName());
      fundDtoList.add(fundPortfolio);
    }
    Long count = portfolioService.countPortfolioByInvestor(investorId);
    return new ResultListWrapper<>(count, fundDtoList);
  }

  @Override
  @Transactional
  public ResultListWrapper<DealNameDto> getDealsByInvestor() {
    Long investorId = sessionBean.getActiveInvestor().getId();
    List<Deal> deals = portfolioService.findAllPortfoliosByInvestor(investorId);
    List<DealNameDto> dealDtoList = new ArrayList<DealNameDto>();
    for (Deal deal : deals) {
      DealNameDto dealPortfolio = new DealNameDto();
      dealPortfolio.setId(deal.getId());
      dealPortfolio.setCompanyName(deal.getCompany().getShortName());
      if (deal.getFirstInvestment() != null) {
        dealPortfolio.setFundShortName(
            deal.getFirstInvestment().getInvestmentEntity().getShortName());
      }
      dealDtoList.add(dealPortfolio);
    }
    Long count = portfolioService.countPortfolioByInvestor(investorId);
    return new ResultListWrapper<DealNameDto>(count, dealDtoList);
  }

  @Override
  @Transactional
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getPortfolioByInvestorByFundId(
      Long fundId,
      Date calculationDate, int lfcy, String searchTerm, Long... invsId) throws IllegalStatementException {
    searchTerm = "%" + searchTerm + "%";
    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();
    List<Deal> deals = portfolioService.findPortfolioByInvestorAndFund(investorId, fundId,
        searchTerm);

    List<DealPortfolioWithPerformanceSimulationDto> dealDto = new ArrayList<DealPortfolioWithPerformanceSimulationDto>();
    for (Deal deal : deals) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = dealOverviewMapper.dealToDealPortfolioWithPerformanceSimulationDto(
          deal);
      PortfolioPerformanceSimulation performance = portfolioSimulator
          .simulatePortfolioPerformance(deal, calculationDate, lfcy, DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      dealPortfolio.setPortfolioSimulation(performance);
      dealDto.add(dealPortfolio);
    }
    Long count = portfolioService.countPortfolioByInvestorAndFund(investorId, fundId);
    return new ResultListWrapper<>(count, dealDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getAllPortfolioByInvestor(
      Date calculationDate,
      int lfcy) throws IllegalStatementException {
    Long investorId = sessionBean.getActiveInvestor().getId();
    List<Deal> deals = portfolioService.findPortfolioByInvestor(investorId);

    List<DealPortfolioWithPerformanceSimulationDto> dealDto = new ArrayList<>();
    for (Deal deal : deals) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = dealOverviewMapper.dealToDealPortfolioWithPerformanceSimulationDto(
          deal);
      PortfolioPerformanceSimulation performance = portfolioSimulator
          .simulatePortfolioPerformance(deal, calculationDate, lfcy, DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      dealPortfolio.setPortfolioSimulation(performance);
      dealDto.add(dealPortfolio);
    }
    Long count = portfolioService.countPortfolioByInvestor(investorId);
    return new ResultListWrapper<>(count, dealDto);
  }

  @Override
  public Date getCutOffDate(Long... invsId) {

    Long investorId = invsId.length > 0 ? invsId[0] : sessionBean.getActiveInvestor().getId();

    List<Fund> funds = fundRepository.findFundsByInvestorId(investorId);
    Date cutOffDate = null;
    List<Date> fundsDate = new ArrayList<>();
    Map<String, List<Date>> datesByCashflowCompany = new HashMap<>();
    for (Fund fund : funds) {
      List<Company> companies = dealRepository.findPortfolioByFundId(
              workflowService.getAllPortfolioStatus(), fund.getId()).stream().map(Deal::getCompany)
          .collect(Collectors.toList());
      List<FundCashflow> filtredFundCashflow = fund.getCashflows().stream()
          .filter(cashflow -> cashflow.isTypeEqualsTo(CashflowTypeEnum.VALUATION))
          .filter(fcashflow -> companies.contains(fcashflow.getCompany()))
          .collect(Collectors.toList());

      if (!checkIfAllCompaniesInPortfolioHasValuation(companies, filtredFundCashflow)) {
        fundsDate.clear();
        break;
      }
      List<Date> dates = filtredFundCashflow.stream()
          .map(FundCashflow::getDate)
          .collect(Collectors.toList());
      filtredFundCashflow.stream()
          .forEach(cashflow -> {
            if (datesByCashflowCompany.containsKey(cashflow.getCompany().getId() + fund.getId().toString())) {
              datesByCashflowCompany.get(cashflow.getCompany().getId() + fund.getId().toString()).add(cashflow.getDate());
            } else {
              datesByCashflowCompany.put(cashflow.getCompany().getId() + fund.getId().toString(), new ArrayList<Date>() {{
                add(cashflow.getDate());
              }});
            }
          });

      fundsDate.addAll(dates);

    }
    for (List<Date> value : datesByCashflowCompany.values()) {
      fundsDate.retainAll(value);
    }

    funds.forEach(
        fund -> fundsDate.retainAll(fund.getValuations().stream().map(ValuationHistory::getCalculationDate).collect(Collectors.toList())));

    cutOffDate = fundsDate.stream().max(Date::compareTo).orElse(null);

    return (invsId.length > 0 && cutOffDate == null) ? new Date() : cutOffDate;

  }

  private boolean checkIfAllCompaniesInPortfolioHasValuation(List<Company> companies, List<FundCashflow> fundCashflows) {
    Set<Company> valuationCompanies = fundCashflows.stream().map(FundCashflow::getCompany).collect(Collectors.toSet());
    return valuationCompanies.containsAll(companies);
  }


  @Override
  @Transactional
  public ResultListWrapper<FundGridDto> getFundsListByInvestor(Date calculationDate) {
    Long investorId = sessionBean.getActiveInvestor().getId();
    Set<Fund> funds = fundPerformanceService.getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(investorId);
    List<Long> fundsIds = funds.stream().map(Fund::getId).toList();
    FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
    //Vector<FundGridDto> fundsDto = new Vector<FundGridDto>();
    Vector<FundGridDto> fundsDto = new Vector<>(Collections.nCopies(fundsIds.size(), null));

    PartialCashflow investorCashflow = null;

    List<Thread> fundPerformanceTasks = new ArrayList<Thread>();
    int fundIndex = 0;
    for (Long fundId : fundsIds) {
      FundPerformanceTask fundPerformanceTask =
          new FundPerformanceTask(
              calculationDate,
              usefulCollectionsWrapper,
              fundsDto,
              fundId,
              fundIndex,
              investorCashflow,
              fundSimulator
          );

      fundIndex++;
      Thread thread = new Thread(fundPerformanceTask);
      fundPerformanceTasks.add(thread);
      thread.start();

    }

    for (Thread thread : fundPerformanceTasks) {
      try {
        thread.join();
      } catch (InterruptedException e) {
        // TODO Auto-generated catch block
        logger.error("An error occurred", e);
      }
    }
    Long count = fundRepository.count();
    ResultListWrapper<FundGridDto> result = new ResultListWrapper<FundGridDto>(count, fundsDto);
    Map<String, Object> totalsMap = calculateTotalsForFundListByInvestor(fundsDto,
        usefulCollectionsWrapper);
    result.setTotals(totalsMap);
    return result;
  }

  private Map<String, Object> calculateTotalsForFundListByInvestor(Vector<FundGridDto> fundList,
      FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper) {
    double euroRateCoeff = 1d;
    double paidIn = 0d;
    double distributed = 0d;
    double residualValue = 0d;
    double totalCommitment = 0d;
    double investedCapital = 0d;
    double realizedValue = 0d;
    double unrealizedValue = 0d;
    double totalValue = 0d;
    boolean isAllFundsHavingSameCurrency = fundList.stream().map(FundGridDto::getCurrency)
        .distinct().allMatch(c -> c.equals("EUR"));
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    for (FundGridDto fund : fundList) {
      if (!isAllFundsHavingSameCurrency && lastFxRates.get(fund.getCurrency()) != 0d) {
        euroRateCoeff = euroRate / lastFxRates.get(fund.getCurrency());
      }
      totalCommitment += fund.getTotalCommitment() * euroRateCoeff;
      FundPerformanceSimulationDto fundPerformanceSimulation = fund.getFundPerformance();
      if (fundPerformanceSimulation.getPaidIn() != null) {
        paidIn += fundPerformanceSimulation.getPaidIn() * euroRateCoeff;
      }
      if (fundPerformanceSimulation.getDistributed() != null) {
        distributed += fundPerformanceSimulation.getDistributed() * euroRateCoeff;
      }
      if (fundPerformanceSimulation.getResidualValue() != null) {
        residualValue += fundPerformanceSimulation.getResidualValue() * euroRateCoeff;
      }
      if (fund.getInvestedCapital() != null) {
        investedCapital += fund.getInvestedCapital() * euroRateCoeff;
      }
      realizedValue += fund.getRealizedValue() * euroRateCoeff;
      unrealizedValue += fund.getUnrealizedValue() * euroRateCoeff;
      if (!Double.isInfinite(euroRateCoeff)) {
        totalValue += fund.getTotalValue() * euroRateCoeff;
      }

    }
    float dpi = (float) (distributed / paidIn);
    float rvpi = (float) (residualValue / paidIn);
    float tvpi = (float) ((distributed + residualValue) / paidIn);

    usefulCollectionsWrapper.addAllToAllCashflows(
        usefulCollectionsWrapper.getValuationEquityCashFlowMapValues());
    usefulCollectionsWrapper.addAllToAllCashflows(
        usefulCollectionsWrapper.getValuationDebtCashFlowMapValues());
    usefulCollectionsWrapper.sortAllCashflows(partialCashflowComparator);

    Double grossIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getAllCashflows());

    usefulCollectionsWrapper
        .addAllToInvestorCashflows(usefulCollectionsWrapper.getResidualInvestorCashflowMapValues());
    usefulCollectionsWrapper.sortInvestorCashflows(partialCashflowComparator);

    Double netIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getInvestorCashflows());
    FundGridDto totalsFundObject = new FundGridDto();
    totalsFundObject.setTotalCommitment(totalCommitment);
    totalsFundObject.getFundPerformance().setDistributed(distributed);
    totalsFundObject.getFundPerformance().setPaidIn(paidIn);
    totalsFundObject.getFundPerformance().setResidualValue(residualValue);
    totalsFundObject.setGrossIrr(grossIrr);
    totalsFundObject.setNetIrr(netIrr);
    totalsFundObject.getFundPerformance().setDpi(dpi);
    totalsFundObject.getFundPerformance().setRvpi(rvpi);
    totalsFundObject.getFundPerformance().setTvpi(tvpi);
    totalsFundObject.setInvestedCapital(investedCapital);
    totalsFundObject.setRealizedValue(realizedValue);
    totalsFundObject.setUnrealizedValue(unrealizedValue);
    totalsFundObject.setTotalValue(totalValue);
    ObjectMapper om = new ObjectMapper();
    Map<String, Object> totalsMap = om.convertValue(totalsFundObject, Map.class);
    return totalsMap;
  }

  @Override
  public FundGridDto getFundPerformance(Long fundId) {
    FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
    //Vector<FundGridDto> fundsDto = new Vector<FundGridDto>();
    Vector<FundGridDto> fundsDto = new Vector<>(Collections.nCopies(1, null));

    PartialCashflow investorCashflow = null;
    FundPerformanceTask fundPerformanceTask =
        new FundPerformanceTask(
            new Date(),
            usefulCollectionsWrapper,
            fundsDto,
            fundId,
            0,
            investorCashflow,
            fundSimulator
        );
    Thread thread = new Thread(fundPerformanceTask);
    thread.start();
    try {
      thread.join();
    } catch (InterruptedException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }

    return fundsDto.firstElement();
  }

}
