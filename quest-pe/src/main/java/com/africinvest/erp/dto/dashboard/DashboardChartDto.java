package com.africinvest.erp.dto.dashboard;

import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardChartDto {

  private Map<Long, Double> grossIrrHistory;

  private Map<Long, Double> netIrrHistory;

  private Map<Long, Double> grossMultipleHistory;

  private Map<Long, Double> totalValueHistory;

  private Map<Long, Double> totalInvestedCapitalHistory;

  private Map<String, Double> distributedHistory;

  private Map<String, Double> residualValueHistory;

  private Map<String, Double> paidInHistory;

  private Map<String, Double> tvpiHistory;

  public Map<String, Double> getDistributedHistory() {
    return distributedHistory;
  }
}
