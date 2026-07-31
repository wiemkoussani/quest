package com.africinvest.erp.dto.deal;


import java.util.List;
import lombok.Data;

@Data
public class PortfolioHistoryUpdateDto {

  private PortfolioHistoryDto portfolioHistory;
  private List<Long> deletedSimulationsId;

}
