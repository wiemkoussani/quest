package com.africinvest.erp.domain.grantManagement;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;


@Getter
@Setter
@Embeddable
public class ApprovedInvestmentPlan {

  private Double awardDecision;

  private Double completed;
}
