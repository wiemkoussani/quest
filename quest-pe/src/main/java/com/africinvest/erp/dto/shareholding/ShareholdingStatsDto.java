package com.africinvest.erp.dto.shareholding;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingStatsDto {

  private Long id;

  private double shareCapital;

  private double totalNbOfShares;

  private double nominalValue;

  private double remainingNumberOfshares;

  private double numberOfBoardSeats;

  private double ekuityCapitalAtTheBoardOfDirectors;

  private double shareholding;
}
