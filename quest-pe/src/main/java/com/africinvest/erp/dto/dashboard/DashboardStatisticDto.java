package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardStatistic;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardStatisticDto {

  private Long id;

  private double paidIn;

  private double distributed;

  private double residualValue;

  private double totalInvestedCapital;

  private double realizedValue;

  private double totalValue;

  private double numberOfInvestments;

  private double numberOfExits;

  private double remainingInvestments;

  private double grossMultiple;

  private double grossMultipleOnExits;

  private double grossIrr;

  private double dpi;

  private double rvpi;

  private double tvpi;

  private double totalFundsRaised;

  private double totalAum;

  private double dryPowder;

  private double exitProceeds;

  private double costUnrealized;

  private double fmvUnrealized;

  private double grossIrrOnExits;

  private double netIrr;

  private double costExited;

  private List<DashboardPtfCompaniesDataDto> listPtfCompanies;

  private List<DashboardMapPipelineCompaniesDto> dashboardMapPipelineCompanies = new ArrayList<DashboardMapPipelineCompaniesDto>();

  private List<DashboardLastPipelineChangesDto> dashboardLastPipelineChangesDto = new ArrayList<DashboardLastPipelineChangesDto>();

  private DashboardChartDto dashboardChartDto = new DashboardChartDto();

  public DashboardStatisticDto() {
  }

  public DashboardStatistic convert() {
    DashboardStatistic dashboard = new DashboardStatistic();
    dashboard.setId(id);
    dashboard.setPaidIn(paidIn);
    dashboard.setDistributed(distributed);
    dashboard.setResidualValue(residualValue);
    dashboard.setTotalInvestedCapital(totalInvestedCapital);
    dashboard.setRealizedValue(realizedValue);
    dashboard.setTotalValue(totalValue);
    dashboard.setNumberOfInvestments(numberOfInvestments);
    dashboard.setNumberOfExits(numberOfExits);
    dashboard.setRemainingInvestments(remainingInvestments);
    dashboard.setGrossMultiple(grossMultiple);
    dashboard.setGrossMultipleOnExits(grossMultipleOnExits);
    dashboard.setGrossIrr(grossIrr);
    dashboard.setDpi(dpi);
    dashboard.setRvpi(rvpi);
    dashboard.setTvpi(tvpi);
    dashboard.setTotalFundsRaised(totalFundsRaised);
    dashboard.setTotalAum(totalAum);
    dashboard.setDryPowder(dryPowder);
    dashboard.setExitProceeds(exitProceeds);
    dashboard.setCostUnrealized(costUnrealized);
    dashboard.setFmvUnrealized(fmvUnrealized);
    dashboard.setGrossIrrOnExits(grossIrrOnExits);
    dashboard.setNetIrr(netIrr);
    dashboard.setCostExited(costExited);
    return dashboard;

  }

}
