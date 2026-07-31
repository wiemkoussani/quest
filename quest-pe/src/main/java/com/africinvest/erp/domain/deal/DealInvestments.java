package com.africinvest.erp.domain.deal;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class DealInvestments {

  @ManyToOne
  private InvestmentEntity firstInvestment;

  @ManyToOne
  private InvestmentEntity secondInvestment;
}
