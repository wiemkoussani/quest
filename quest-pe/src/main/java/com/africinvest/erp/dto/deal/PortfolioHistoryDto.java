package com.africinvest.erp.dto.deal;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioHistoryDto {

  private Long id;

  private DealNameDto deal;

  private boolean forcedIndicators;

  private List<PortfolioPerformanceSimulationHistoryDto> simulationsHistory = new ArrayList<>();
}
