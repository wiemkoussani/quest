package com.africinvest.erp.service.impl.Dashboard;

import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.dashboard.*;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealStatus;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.ChartTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.dashboard.*;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.service.Dashboard.IDashboardIndicatorCalculator;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.CalculationUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardIndicatorCalculatorImpl implements IDashboardIndicatorCalculator {

  public static final int DIVISOR_FOR_CONVERSION = 1000000;
  public static final int BASE_MULTIPLIER = 100;
  public static final int SCALING_FACTOR = 100;
  public static final double DIVISION_CONSTANT = 100d;
  public static final int MULTIPLICATION_FACTOR = 10;
  public static final int MULTIPLICATION_DIVISOR = 10;
  public static final int DEFAULT_PAGE_SIZE = 7;

  private final FundShareholdingRepository fundShareholdingRepository;

  private final CapitalCallAndDistRepository capitalCallAndDistRepository;

  private final DealRepository dealRepository;

  private final FundCashflowRepository fundCashflowRepository;

  private final FundRepository fundRepository;

  private final CompanyRepository companyRepository;

  private final DashboardStatisticRepository dashboardStatisticRepository;

  private final DashboardPtfCompaniesDataRepository dashboardPtfCompaniesDataRepository;

  private final DashboardLastPipelineChangesRepository dashboardLastPipelineChangesRepository;

  private final DashboardChartRepository dashboardChartRepository;

  private final DashboardMapPipelineCompaniesRepository dashboardMapRepository;

  private final CountryRepository countryRepository;

  private final IForexService forexService;

  private final IPortfolioService portfolioService;

  private final LocationMapper locationMapper;

  @Scheduled(cron = "${cron.schedule.daily.at.seven}")
  @Transactional
  public void calculateDashboardIndicators() {
    long start = System.currentTimeMillis();
    Date calculationDate = new Date();

    double paidIn = 0, distributed = 0, totalFundsRaised, dryPowder;
    double totalCostOfUnrealized = 0, totalAum = 0, totalInvestedCapital = 0;
    double totalCostOfExited = 0, grossIrr = 0, grossMultipleOnExits = 0;
    double netIrr = 0, dpi = 0, rvpi = 0, tvpi = 0, residualValue = 0;
    double grossMultiple = 0, totalGrossIrrOnExit = 0, exitProceeds = 0;
    double fmv = 0, totalValue = 0;

    long numberOfExits = companyRepository.countExitedAndPartiallyExitedPortfolioCompanies();
    long numberOfInvestments = companyRepository.countInPortfolioAndExitedAndPartiallyExitedPortfolioCompanies();
    long remainingInvestments = companyRepository.countInPortfolioAndPartiallyExitedPortfolioCompanies();

    List<CapitalCallAndDist> capitalCallsAndDist = capitalCallAndDistRepository.findAll();
    Map<Long, List<FundCashflow>> fundCashflowsByFund =
        fundCashflowRepository.findAll().stream().collect(Collectors.groupingBy(f -> f.getFund().getId()));

    Map<String, Double> rates = forexService.getRecentRates(calculationDate);
    double euro = rates.get("EUR");
    totalFundsRaised = fundShareholdingRepository.sumAllCommitments();

    // PaidIn & Distributed
    HashMap<Investor, PartialCashflow> residualInvestorCashflowMap = new HashMap<>();
    List<PartialCashflow> investorCashflows = new ArrayList<>();

    for (CapitalCallAndDist cap : capitalCallsAndDist) {
      if (cap.getTypeCashflow() == null) {
        continue;
      }

      double fundCurrencyRate = rates.getOrDefault(cap.getFund().getCurrency().getName(), euro);
      double constant = fundCurrencyRate / euro;

      paidIn = calculatePaidIn(cap, calculationDate, paidIn, constant, investorCashflows);
      distributed = calculateDistribution(cap, calculationDate, distributed, constant, investorCashflows);
      manageResidualCapitalCallAndDistribution(cap, calculationDate, residualInvestorCashflowMap, constant);
    }

    investorCashflows.addAll(residualInvestorCashflowMap.values());
    investorCashflows.sort(Comparator.comparing(PartialCashflow::getDate));
    netIrr = Optional.ofNullable(CalculationUtils.calculateIRR(investorCashflows)).orElse(0.0);
    dryPowder = totalFundsRaised - paidIn;

    List<Fund> funds = fundRepository.findByOrderByCreationDateDesc();
    Map<String, Map<String, Double>> netMultipleChart = new HashMap<>();

    List<PartialCashflow> allPartialCashflows = new ArrayList<>();
    List<PartialCashflow> partialCashflows = new ArrayList<>();

    for (Fund fund : funds) {
      double fundCurrencyRate = rates.getOrDefault(fund.getCurrency() != null ? fund.getCurrency().getName() : null, euro);
      double constant = fundCurrencyRate / euro;

      Map<String, Double> fundIndicators = getFundIndicators(fund, euro, calculationDate);
      netMultipleChart.put(fund.getShortName(), fundIndicators);
      residualValue += fundIndicators.get("ResidualValue");

      List<Deal> deals = portfolioService.findPortfolioByFundId(fund.getId());
      List<FundCashflow> cashflows = fundCashflowsByFund.getOrDefault(fund.getId(), Collections.emptyList());

      for (Deal deal : deals) {
        Company company = deal.getCompany();
        List<FundCashflow> companyCashflows = cashflows.stream()
            .filter(c -> c.getCompany() != null && c.getCompany().getId().equals(company.getId()))
            .collect(Collectors.toList());

        if (companyCashflows.isEmpty()) {
          continue;
        }

        // === Inline cashflow logic (same as your original) ===
        Date dateOfLastValoEquity = new Date(Long.MIN_VALUE);
        Date dateOfLastValoDebt = new Date(Long.MIN_VALUE);
        Date dateOfLastDivestmentDebt = new Date(Long.MIN_VALUE);
        Date dateOfLastDivestmentEquity = new Date(Long.MIN_VALUE);

        double lastValoEquityAmount = 0, lastValoDebtAmount = 0;
        double investedInDebt = 0, investedInEquity = 0;
        double totalDivestedDebtAmount = 0, totalInvestedDebtAmount = 0;
        double realizedProceeds = 0, totalOfCurrentProceeds = 0;
        double totalOfCurrentProceedsDebt = 0, totalOfCurrentProceedsEquity = 0;
        double realizedDividendsAndInterests = 0;
        double divestedPartDebt = 0, divestedPartEquity = 0;
        double totalInvested = 0, costOfExited = 0, costOfUnrealized = 0;
        double unrealizedDividendsAndInterests = 0;
        double unrealizedCapitalGain = 0, capitalGain = 0, overallCapitalGain = 0;
        double costMultiple = 0, overallCostMultiple = 0;
        double lastValoAmount = 0, costOfExitedDebt = 0, costOfExitedEquity = 0;
        double totalInvestedCapitalForDeal = 0;

        // iterate cashflows (same as before)
        for (FundCashflow cashflow : companyCashflows) {
          Date cfDate = cashflow.getDate();
          if (cfDate.after(calculationDate)) {
            continue;
          }

          CashflowInstrumentEnum instrument = cashflow.getTransactionNature().getInstrument();
          CashflowTypeEnum type = cashflow.getTransactionNature().getType();
          double amount = cashflow.getAmountInFcy() * cashflow.getTransactionNature().getSign() * constant;

          if (type == CashflowTypeEnum.DIVESTMENT) {
            realizedProceeds += amount;
            if (instrument == CashflowInstrumentEnum.DEBT && cfDate.after(dateOfLastDivestmentDebt)) {
              dateOfLastDivestmentDebt = cfDate;
            }
            if (instrument == CashflowInstrumentEnum.EQUITY && cfDate.after(dateOfLastDivestmentEquity)) {
              dateOfLastDivestmentEquity = cfDate;
            }
          } else if (type == CashflowTypeEnum.VALUATION) {
            if (instrument == CashflowInstrumentEnum.EQUITY && cfDate.after(dateOfLastValoEquity)) {
              dateOfLastValoEquity = cfDate;
              lastValoEquityAmount = amount;
            } else if (instrument == CashflowInstrumentEnum.DEBT && cfDate.after(dateOfLastValoDebt)) {
              dateOfLastValoDebt = cfDate;
              lastValoDebtAmount = amount;
            }
          } else if (type == CashflowTypeEnum.INVESTMENT) {
            if (instrument == CashflowInstrumentEnum.EQUITY) {
              investedInEquity += amount;
            } else if (instrument == CashflowInstrumentEnum.DEBT) {
              investedInDebt += amount;
              totalInvestedDebtAmount += amount;
            }
          } else if (type == CashflowTypeEnum.CURRENT_PROCEEDS) {
            totalOfCurrentProceeds += amount;
          }
        }

        // post processing (same logic)
        lastValoAmount = lastValoDebtAmount + lastValoEquityAmount;
        totalInvested = investedInDebt + investedInEquity;
        costOfUnrealized = totalInvested - costOfExited;

        unrealizedDividendsAndInterests = totalOfCurrentProceeds - realizedDividendsAndInterests;
        unrealizedCapitalGain = lastValoAmount + unrealizedDividendsAndInterests - costOfUnrealized;
        capitalGain = realizedProceeds + realizedDividendsAndInterests - costOfExited;
        overallCapitalGain = capitalGain + unrealizedCapitalGain;
        overallCostMultiple = totalInvested > 0
            ? Math.round(((overallCapitalGain / totalInvested) + 1) * 10.0) / 10.0
            : 0;

        grossMultiple += overallCostMultiple;
        totalInvestedCapital += totalInvested;
        totalCostOfUnrealized += costOfUnrealized;
        totalCostOfExited += costOfExited;
        fmv += lastValoAmount;
        exitProceeds += realizedProceeds;
      }
    }

    // DPI / RVPI / TVPI
    if (paidIn != 0) {
      dpi = -distributed / paidIn;
      rvpi = -residualValue / paidIn;
      tvpi = dpi + rvpi;
    }

    totalValue = exitProceeds + fmv;
    grossIrr = Optional.ofNullable(CalculationUtils.calculateIRR(allPartialCashflows)).orElse(0.0);
    totalGrossIrrOnExit = Optional.ofNullable(CalculationUtils.calculateIRR(partialCashflows)).orElse(0.0);
    totalAum = totalCostOfUnrealized + dryPowder;

    DashboardStatistic dashboard = new DashboardStatistic();
    dashboard.setTotalFundsRaised(totalFundsRaised);
    dashboard.setPaidIn(paidIn / 1_000_000);
    dashboard.setDistributed(distributed / 1_000_000);
    dashboard.setResidualValue(residualValue / 1_000_000);
    dashboard.setDryPowder(dryPowder / 1_000_000);
    dashboard.setTotalAum(totalAum / 1_000_000);
    dashboard.setTotalInvestedCapital(totalInvestedCapital / 1_000_000);
    dashboard.setCostExited(totalCostOfExited / 1_000_000);
    dashboard.setExitProceeds(exitProceeds / 1_000_000);
    dashboard.setCostUnrealized(totalCostOfUnrealized / 1_000_000);
    dashboard.setFmvUnrealized(fmv / 1_000_000);
    dashboard.setTotalValue(totalValue / 1_000_000);
    dashboard.setNumberOfInvestments(numberOfInvestments);
    dashboard.setNumberOfExits(numberOfExits);
    dashboard.setRemainingInvestments(remainingInvestments);
    dashboard.setGrossMultiple(grossMultiple);
    dashboard.setGrossMultipleOnExits(grossMultipleOnExits);
    dashboard.setGrossIrr(grossIrr);
    dashboard.setGrossIrrOnExits(totalGrossIrrOnExit);
    dashboard.setNetIrr(netIrr);
    dashboard.setDpi(dpi);
    dashboard.setRvpi(rvpi);
    dashboard.setTvpi(tvpi);
    dashboard.setValuationDate(new Date());

    dashboardStatisticRepository.save(dashboard);

    calculateDashboardMap();
    calculateDashboardLastPipelineChanges();
    calculateGrossAndNetIrrAndGrossMultipleChart(grossIrr, netIrr, grossMultiple, totalValue, totalInvestedCapital);
    calculateDashboardPtfCompanies();
    calculateNetMultipleChart(netMultipleChart);

    System.out.println("Execution time: " + (System.currentTimeMillis() - start) + " ms");
  }

  public Map<String, Double> getFundIndicators(Fund fund, double euro, Date calculationDate) {
    double residualValueFund = 0;
    Date maxValuationDate = new Date(Long.MIN_VALUE);
    double paidInFund = 0;
    double distributedFund = 0;
    double tvpiFund = 0;
    double companyCurrencyRate = euro;
    for (ValuationHistory valuation : fund.getValuations()) {
      if (valuation.getCalculationDate().getTime() <= calculationDate.getTime()
          && maxValuationDate.getTime() < valuation.getCalculationDate().getTime()) {
        residualValueFund = valuation.getResidualValue();
        paidInFund = valuation.getPaidIn();
        distributedFund = valuation.getDistributed();
        tvpiFund = valuation.getTvpi();
        maxValuationDate = valuation.getCalculationDate();
      }
    }
    Map<String, Double> fundIndicators = new HashMap<>();
    fundIndicators.put("PaidIn", paidInFund);
    fundIndicators.put("Distributed", distributedFund);
    fundIndicators.put("ResidualValue", residualValueFund);
    fundIndicators.put("Tvpi", tvpiFund);
    return fundIndicators;
  }

  private void manageResidualCapitalCallAndDistribution(CapitalCallAndDist cap, Date calculationDate,
      HashMap<Investor, PartialCashflow> residualInvestorCashflowMap,
      double constant) {
    PartialCashflow investorCashflow;
    if (cap.isResidualValue() && cap.getDate().getTime() <= calculationDate.getTime()) {
      investorCashflow = residualInvestorCashflowMap.get(cap.getInvestor());
      if (investorCashflow == null) {
        residualInvestorCashflowMap.put(cap.getInvestor(),
            new PartialCashflow(cap.getDate(), cap.getSignedAmount() * constant));
      } else {
        if (cap.getDate().getTime() >= investorCashflow.getDate().getTime()) {
          residualInvestorCashflowMap.put(cap.getInvestor(),
              new PartialCashflow(cap.getDate(), cap.getSignedAmount() * constant));
        }

      }

    }
  }

  private double calculateDistribution(CapitalCallAndDist cap, Date calculationDate, double distributed, double constant,
      List<PartialCashflow> investorCashflows) {
    if ((cap.isDistribution() && cap.getDate().getTime() <= calculationDate.getTime())) {
      distributed = distributed + cap.getSignedAmount() * constant;
      investorCashflows.add(
          new PartialCashflow(cap.getDate(), cap.getSignedAmount() * constant));
    }
    return distributed;
  }

  private double calculatePaidIn(CapitalCallAndDist cap, Date calculationDate, double paidIn, double constant,
      List<PartialCashflow> investorCashflows) {
    if (cap.isCapitalCall() && cap.getDate().getTime() <= calculationDate.getTime()) {
      paidIn = paidIn + cap.getSignedAmount() * constant;
      investorCashflows.add(
          new PartialCashflow(cap.getDate(), cap.getSignedAmount() * constant));
    }
    return paidIn;
  }

  public void calculateDashboardMap() {

    dashboardMapRepository.deleteAll();
    List<Country> countries = countryRepository.findAllByOrderBySortRank();
    int nb = 0;
    for (Country country : countries) {
      nb = companyRepository.countPipelineCompaniesByCountry(country.getId());
      if (nb != 0) {
        DashboardMapPipelineCompanies dashboardMap = new DashboardMapPipelineCompanies();
        dashboardMap.setCountry(country.getName());
        dashboardMap.setPipelineCompaniesNumber(nb);
        dashboardMap.setLatitude(country.getLatitude());
        dashboardMap.setLongitude(country.getLongitude());
        dashboardMapRepository.save(dashboardMap);
      }

    }
  }

  public void calculateDashboardLastPipelineChanges() {
    // requete + save
    List<Deal> deals = dealRepository.findDealLastPipelineChanges(PageRequest.of(0, DEFAULT_PAGE_SIZE));
    dashboardLastPipelineChangesRepository.deleteAll();
    for (Deal deal : deals) {
      DashboardLastPipelineChanges pipeline = new DashboardLastPipelineChanges();
      // set dealStatus
      if (deal.getCurrentFollowOnDeal() != null
          && deal.getCurrentFollowOnDeal().getProcess() != null) {
        pipeline.setStatus(
            deal.getCurrentFollowOnDeal().getProcess().getCurrentStatus().getName().name());
      } else if (deal.getProcess() != null) {
        DealStatus status = deal.getProcess().getCurrentStatus();
        if (status.isDead()) {
          pipeline.setStatus("DEAD");
        } else if (status.getOnHold()) {
          pipeline.setStatus("ON HOLD");
        } else {
          pipeline.setStatus(status.getName().name());
        }
      }
      // setCompany
      pipeline.setCompany(deal.getCompany().getShortName());

      // set Country
      if (deal.getCompany().getFullAddress() != null && deal.getCompany().getFullAddress().getCountry() != null) {
        pipeline.setCountry(
            locationMapper.locationToLocationDto(deal.getCompany().getFullAddress().getCountry()).getName());
      }
      dashboardLastPipelineChangesRepository.save(pipeline);

    }
  }

  public void calculateDashboardPtfCompanies() {
    DashboardPtfCompaniesData ptfCompany = new DashboardPtfCompaniesData();
    ptfCompany.setCreationDate(new Date());
    ptfCompany.setPtfNumber(companyRepository.countInPortfolioCompanies());
    ptfCompany.setWatchNumber(companyRepository.countWatchListCompanies());
    dashboardPtfCompaniesDataRepository.save(ptfCompany);
  }

  public void calculateGrossAndNetIrrAndGrossMultipleChart(double grossIrr, double netIrr,
      double grossMultiple,
      double totalValue, double totalInvestedCapital) {

    Date creationDate = new Date();

    DashboardChart grossIrrChart = new DashboardChart();
    grossIrrChart.setCreationDate(creationDate);
    grossIrrChart.setType(ChartTypeEnum.GROSS_IRR);
    grossIrrChart.setValue(grossIrr);
    dashboardChartRepository.save(grossIrrChart);

    DashboardChart netIrrChart = new DashboardChart();
    netIrrChart.setCreationDate(creationDate);
    netIrrChart.setType(ChartTypeEnum.NET_IRR);
    netIrrChart.setValue(netIrr);
    dashboardChartRepository.save(netIrrChart);

    DashboardChart grossMultipleChart = new DashboardChart();
    grossMultipleChart.setCreationDate(creationDate);
    grossMultipleChart.setType(ChartTypeEnum.GROSS_MULTIPLE);
    grossMultipleChart.setValue(grossMultiple);
    dashboardChartRepository.save(grossMultipleChart);

    DashboardChart totalValueChart = new DashboardChart();
    totalValueChart.setCreationDate(creationDate);
    totalValueChart.setType(ChartTypeEnum.TOTAL_VALUE);
    totalValueChart.setValue(totalValue);
    dashboardChartRepository.save(totalValueChart);

    DashboardChart totalInvestedCapitalChart = new DashboardChart();
    totalInvestedCapitalChart.setCreationDate(creationDate);
    totalInvestedCapitalChart.setType(ChartTypeEnum.TOTAL_INVESTED_CAPITAL);
    totalInvestedCapitalChart.setValue(totalInvestedCapital);
    dashboardChartRepository.save(totalInvestedCapitalChart);

  }

  public void calculateNetMultipleChart(Map<String, Map<String, Double>> netMultipleChart) {
    for (String fundName : netMultipleChart.keySet()) {
      Date creationDate = new Date();

      DashboardChart paidInChart = new DashboardChart();
      paidInChart.setCreationDate(creationDate);
      paidInChart.setFundName(fundName);
      paidInChart.setType(ChartTypeEnum.PAID_IN);
      paidInChart.setValue(netMultipleChart.get(fundName).get("PaidIn"));
      dashboardChartRepository.save(paidInChart);

      DashboardChart distributedChart = new DashboardChart();
      distributedChart.setCreationDate(creationDate);
      distributedChart.setFundName(fundName);
      distributedChart.setType(ChartTypeEnum.DISTRIBUTED);
      distributedChart.setValue(netMultipleChart.get(fundName).get("Distributed"));
      dashboardChartRepository.save(distributedChart);

      DashboardChart residualValueChart = new DashboardChart();
      residualValueChart.setCreationDate(creationDate);
      residualValueChart.setFundName(fundName);
      residualValueChart.setType(ChartTypeEnum.RESIDUAL_VALUE);
      residualValueChart.setValue(netMultipleChart.get(fundName).get("ResidualValue"));
      dashboardChartRepository.save(residualValueChart);

      DashboardChart tvpiChart = new DashboardChart();
      tvpiChart.setCreationDate(creationDate);
      tvpiChart.setFundName(fundName);
      tvpiChart.setType(ChartTypeEnum.TVPI);
      tvpiChart.setValue(netMultipleChart.get(fundName).get("Tvpi"));
      dashboardChartRepository.save(tvpiChart);

    }
  }

}
