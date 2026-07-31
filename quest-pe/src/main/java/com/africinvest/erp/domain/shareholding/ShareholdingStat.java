package com.africinvest.erp.domain.shareholding;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ShareholdingStat {

  private Double newShareIssued;

  private Double preTotalShares;

  private Double preSharePrice;

  private Double preInvestmentValuation;

  private Double postTotalShares;

  private Double postSharePrice;

  private Double postInvestmentValuation;

  public ShareholdingStat(Double postTotalShares, Double postInvestmentValuation,
      Double newShareIssued, Double preInvestmentValuation, Double preSharePrice,
      Double preTotalShares, Double postSharePrice) {
    this.postTotalShares = postTotalShares;
    this.postInvestmentValuation = postInvestmentValuation;
    this.newShareIssued = newShareIssued;
    this.preInvestmentValuation = preInvestmentValuation;
    this.preSharePrice = preSharePrice;
    this.preTotalShares = preTotalShares;
    this.postSharePrice = postSharePrice;
  }

  public ShareholdingStat() {
  }
}
