package com.africinvest.erp.dto.spv;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShareholdingSPVStatsDto {

  private Long id;

  private double shareCapital;

  private double totalNbOfShares;

  private double nominalValue;

  private double remainingNumberOfshares;
}
