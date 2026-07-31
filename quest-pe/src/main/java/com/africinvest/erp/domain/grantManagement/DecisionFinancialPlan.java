package com.africinvest.erp.domain.grantManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Embeddable;

@Getter
@Setter
@Embeddable
public class DecisionFinancialPlan {

  private Double amount;

  private Double percentage;
}
