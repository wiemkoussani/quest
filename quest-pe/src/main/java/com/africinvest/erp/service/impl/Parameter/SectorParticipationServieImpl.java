package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.FundPerformanceUsefulCollectionsWrapper;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.commons.EntityParticipationOverallSimulationDto;
import com.africinvest.erp.dto.commons.EntityParticipationSimulationDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.SectorParticipationTree;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.ISectorParticipationService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.formatters.NumericFormatter;
import java.io.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SectorParticipationServieImpl implements ISectorParticipationService {

  public static final float PERCENTAGE_BASE = 100f;
  public static final int MAXIMUM_FRACTION_DIGITS = 8;
  private final CalculationKey calculationKey = CalculationKey.SECTORS_MODE;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IForexService forexService;
  private final IQuestConfigService questConfigService;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final GICSMapper gICSMapper;
  private PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();

  @Value("${application.client}")
  private String client;

  @Override
  @Transactional
  public SectorParticipationTree constructSectorParticipationTree(
      List<FundCashflow> investorDealsCashflows, boolean summingToEuro) {
    Fund fund;
    double euroRateCoeff = 0;
    Currency currency = null;
    Company company;
    Map<String, Double> lastFxRates = new HashMap<>();
    double euroRate = 0d;
    Double totalInvestedAmount = 0d;

    SectorParticipationTree sectorParticipationTree = new SectorParticipationTree();
    if (summingToEuro) {
      lastFxRates = forexService.getRecentRates(new Date());
      euroRate = lastFxRates.get("EUR");
    }
    PrintWriter pw = null;
    OutputStream os = null;
    DecimalFormat df = null;
    try {
      os = new FileOutputStream("cashflows.out");
      pw = new PrintWriter(new OutputStreamWriter(os, "UTF-8"));
      df = new DecimalFormat("#");
      df.setMaximumFractionDigits(MAXIMUM_FRACTION_DIGITS);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    for (FundCashflow cf : investorDealsCashflows) {
      company = cf.getCompany();
      if (summingToEuro) {
        fund = cf.getFund();
        currency = fund.getCurrency();
        euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
      }
      totalInvestedAmount = calculateInvestmentValueBySector(summingToEuro, cf, company, euroRateCoeff, totalInvestedAmount, pw, df,
          sectorParticipationTree);
    }
    sectorParticipationTree.calculateAndSetTotalInvested();
    sectorParticipationTree.calculateSectorTreePercentages();

    return sectorParticipationTree;
  }

  private List<SectorInfo> getSectorParticipation(Company company) {
    return company.getSectorsParticipation().stream()
        .map(participation -> new SectorInfo(participation.getSector(), participation.getPercent()))
        .collect(Collectors.toList());
  }

  private List<SectorInfo> getCompanySectors(Company company) {
    return company.getCompanySector().stream()
        .filter(gics -> Objects.equals(gics.getId(), company.getPredominantPrimarySectorId()))
        .map(gics -> new SectorInfo(gics, PERCENTAGE_BASE))
        .collect(Collectors.toList());
  }

  private Double calculateInvestmentValueBySector(boolean summingToEuro, FundCashflow cf, Company company, double euroRateCoeff,
      Double totalInvestedAmount, PrintWriter pw, DecimalFormat df, SectorParticipationTree sectorParticipationTree) {
    ReportingDistributionDto investmentValue;
    GICSDto gicsDto;
    Double investedAmount;
    Double partialInvestedAmount;
    /**
     * sectorParticipation : for GICS sectors
     * companySectors : for primary sectors
     **/
    List<SectorInfo> sectorInfoList = new ArrayList<>();
    if (questConfigService.isApplicableValue(calculationKey, CalculationMode.GICS_SECTOR)) {
      sectorInfoList = getSectorParticipation(company);
    } else if (questConfigService.isApplicableValue(calculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      sectorInfoList = getCompanySectors(company);
    }

    for (SectorInfo sectorInfo : sectorInfoList) {
      gicsDto = gICSMapper.gicsToGICSDto(sectorInfo.getSector());
      investedAmount = summingToEuro ? cf.getAmountInFcy() * euroRateCoeff : cf.getAmountInFcy();
      totalInvestedAmount += investedAmount;
      partialInvestedAmount = investedAmount * (sectorInfo.getPercent() / PERCENTAGE_BASE);

      pw.println(
          company.getId() + " \t " + company.getShortName() + " \t " + df.format(investedAmount)
              + " \t " + sectorInfo.getSector().getGenericName() + " \t "
              + sectorInfo.getPercent() + " \t " + df.format(partialInvestedAmount));
      pw.flush();

      investmentValue = new ReportingDistributionDto(gicsDto.getName(), partialInvestedAmount);
      sectorParticipationTree.insertNodeInTree(gicsDto, investmentValue);
    }

    return totalInvestedAmount;
  }


  @Override
  @Transactional
  public List<EntityParticipationOverallSimulationDto> constructSectorParticipationIRRTree(
      List<Deal> deals)
      throws IllegalStatementException {
    GICSDto gicsDto;
    EntityParticipationOverallSimulationDto sectorOverallSimulation = null;
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> totalSectorSimulationBySubIndustry = new HashMap<>();
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> totalInvestmentsByIndustry = null;
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> totalInvestmentsByGroupIndustry = null;
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> totalInvestmentsBySector = null;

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

      for (GICSParticipation participation : deal.getCompany().getSectorsParticipation()) {
        gicsDto = gICSMapper.gicsToGICSDto(participation.getSector());
        sectorOverallSimulation = totalSectorSimulationBySubIndustry.get(gicsDto);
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
        if (sectorOverallSimulation == null) {
          EntityParticipationSimulationDto sectorSimulation = new EntityParticipationSimulationDto(
              gicsDto.getName(), partialCashflows, overallPerformance,
              participation.getPercent() / PERCENTAGE_BASE);
          sectorOverallSimulation = new EntityParticipationOverallSimulationDto(gicsDto.getName(),
              sectorSimulation);
        } else {
          sectorOverallSimulation.getEntityParticipationSimulationDto().addToSimulationWithCoef(
              partialCashflows, overallPerformance, participation.getPercent() / PERCENTAGE_BASE);

        }
        totalSectorSimulationBySubIndustry.put(gicsDto, sectorOverallSimulation);
      }
    }
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> overallSectorSimulationBySubIndustry = calculateOverallSectorSimulation(
        totalSectorSimulationBySubIndustry);
    totalInvestmentsByIndustry = buildNextLevelOfSectorParticipationSimulationTree(
        overallSectorSimulationBySubIndustry);
    totalInvestmentsByGroupIndustry = buildNextLevelOfSectorParticipationSimulationTree(
        totalInvestmentsByIndustry);
    totalInvestmentsBySector = buildNextLevelOfSectorParticipationSimulationTree(
        totalInvestmentsByGroupIndustry);

    return new ArrayList<>(
        totalInvestmentsBySector.values());
  }

  @Transactional
  public HashMap<GICSDto, EntityParticipationOverallSimulationDto> calculateOverallSectorSimulation(
      HashMap<GICSDto, EntityParticipationOverallSimulationDto> sectorSimulationsBySubIndustry) {
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> overallSectorSimulationBySubIndustry = new HashMap<>();
    for (Map.Entry<GICSDto, EntityParticipationOverallSimulationDto> entry : sectorSimulationsBySubIndustry
        .entrySet()) {
      EntityParticipationOverallSimulationDto overallSectorSimulation = new EntityParticipationOverallSimulationDto();
      EntityParticipationSimulationDto simulation = entry.getValue()
          .getEntityParticipationSimulationDto();
      FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
      usefulCollectionsWrapper.addAllToAllCashflows(simulation.getPartialCashflows());
      usefulCollectionsWrapper.sortAllCashflows(partialCashflowComparator);
      Double grossIrr = CalculationUtils.calculateIRR(usefulCollectionsWrapper.getAllCashflows());
      overallSectorSimulation.setGrossIrr(grossIrr);
      overallSectorSimulation.setOverallCostMultiple(NumericFormatter.formatMultipleFloat(
          ((simulation.getUnrealizedDividendsAndInterests() + simulation.getDividendsAndInterests()
              + simulation.getFmv() + simulation.getRealizedProceeds())
              / simulation.getTotalInvested())));
      overallSectorSimulation.setEntityParticipationSimulationDto(simulation);
      overallSectorSimulation.setName(entry.getKey().getName());
      overallSectorSimulation.setNodes(entry.getValue().getNodes());
      overallSectorSimulationBySubIndustry.put(entry.getKey(), overallSectorSimulation);
    }
    return overallSectorSimulationBySubIndustry;
  }

  @Transactional
  public HashMap<GICSDto, EntityParticipationOverallSimulationDto> buildNextLevelOfSectorParticipationSimulationTree(
      HashMap<GICSDto, EntityParticipationOverallSimulationDto> overallSectorSimulationBySubIndustry) {
    HashMap<GICSDto, EntityParticipationOverallSimulationDto> nextLevelOfSectorParticipationTree = new HashMap<>();
    EntityParticipationOverallSimulationDto parentSectorSimulation = null;
    GICSDto gicsDto;
    EntityParticipationOverallSimulationDto sectorSimulation = null;
    for (Map.Entry<GICSDto, EntityParticipationOverallSimulationDto> entry : overallSectorSimulationBySubIndustry
        .entrySet()) {
      gicsDto = entry.getKey();
      if (Objects.nonNull(gicsDto.getParent()) && Objects.nonNull(gicsDto.getParent().getName())) {
        sectorSimulation = entry.getValue();
        parentSectorSimulation = nextLevelOfSectorParticipationTree.get(gicsDto.getParent());

        if (parentSectorSimulation == null) {
          parentSectorSimulation = new EntityParticipationOverallSimulationDto(gicsDto,
              sectorSimulation.getGrossIrr(), sectorSimulation.getOverallCostMultiple(),
              sectorSimulation.getEntityParticipationSimulationDto());
          parentSectorSimulation.addToNodes(sectorSimulation);
        } else {
          parentSectorSimulation.getEntityParticipationSimulationDto()
              .addToSimulation(sectorSimulation.getEntityParticipationSimulationDto());
          parentSectorSimulation.addToNodes(sectorSimulation);
        }
        nextLevelOfSectorParticipationTree.put(gicsDto.getParent(), parentSectorSimulation);
        nextLevelOfSectorParticipationTree = calculateOverallSectorSimulation(
            nextLevelOfSectorParticipationTree);
      }

    }
    return nextLevelOfSectorParticipationTree;
  }

  @AllArgsConstructor
  @Getter
  private class SectorInfo {

    private final GICS sector;
    private final float percent;
  }
}
