package com.africinvest.erp.dto.commons;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EntityParticipationSimulationDto {

  private String name;

  private double dividendsAndInterests;

  private double unrealizedDividendsAndInterests;

  private double fmv;

  private double realizedProceeds;

  private double totalInvested;

  private List<PartialCashflow> partialCashflows = new ArrayList<PartialCashflow>();

  public EntityParticipationSimulationDto(String name, List<PartialCashflow> partialCashflows,
      PortfolioPerformanceSimulation overallPerformance, double coef) {
    this.name = name;
    this.partialCashflows = partialCashflows;
    this.dividendsAndInterests = coef * overallPerformance.getDividendsAndInterests();
    this.unrealizedDividendsAndInterests =
        coef * overallPerformance.getUnrealizedDividendsAndInterests();
    this.fmv = coef * overallPerformance.getFmv();
    this.realizedProceeds = coef * overallPerformance.getRealizedProceeds();
    this.totalInvested = coef * overallPerformance.getTotalInvested();
  }

  public EntityParticipationSimulationDto() {
  }

  public void addToSimulationWithCoef(List<PartialCashflow> partialCashflows,
      PortfolioPerformanceSimulation overallPerformance, double coef) {
    this.partialCashflows.addAll(partialCashflows);
    this.dividendsAndInterests += NumericFormatter
        .formatAmount(coef * overallPerformance.getDividendsAndInterests());
    this.unrealizedDividendsAndInterests += NumericFormatter
        .formatAmount(coef * overallPerformance.getUnrealizedDividendsAndInterests());
    this.fmv += NumericFormatter.formatAmount(coef * overallPerformance.getFmv());
    this.realizedProceeds += NumericFormatter.formatAmount(
        coef * overallPerformance.getRealizedProceeds());
    this.totalInvested += NumericFormatter.formatAmount(
        coef * overallPerformance.getTotalInvested());
  }

  public void addToSimulation(EntityParticipationSimulationDto sectorParticipationSimulationDto) {
    this.partialCashflows.addAll(sectorParticipationSimulationDto.getPartialCashflows());
    this.dividendsAndInterests += NumericFormatter
        .formatAmount(sectorParticipationSimulationDto.getDividendsAndInterests());
    this.unrealizedDividendsAndInterests += NumericFormatter
        .formatAmount(sectorParticipationSimulationDto.getUnrealizedDividendsAndInterests());
    this.fmv += NumericFormatter.formatAmount(sectorParticipationSimulationDto.getFmv());
    this.realizedProceeds += NumericFormatter.formatAmount(
        sectorParticipationSimulationDto.getRealizedProceeds());
    this.totalInvested += NumericFormatter.formatAmount(
        sectorParticipationSimulationDto.getTotalInvested());
  }

}
