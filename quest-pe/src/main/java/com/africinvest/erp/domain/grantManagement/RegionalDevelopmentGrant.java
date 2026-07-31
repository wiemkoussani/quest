package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class RegionalDevelopmentGrant extends FtiGrant {

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  private InfrastructureExpenses infrastructureExpenses;

  @ManyToOne
  private Parameter type;

  private Double investmentAmount;

  private Double benefitPercentage;

  private Double premiumToBeVerified;

  private Boolean hasInfrastructureRight;

  public RegionalDevelopmentGrant(RegionalDevelopmentGrant regionalDevelopmentGrant, InfrastructureExpenses infrastructureExpenses) {
    super(regionalDevelopmentGrant);
    this.infrastructureExpenses = infrastructureExpenses;
    this.type = regionalDevelopmentGrant.type;
    this.investmentAmount = regionalDevelopmentGrant.investmentAmount;
    this.benefitPercentage = regionalDevelopmentGrant.benefitPercentage;
    this.premiumToBeVerified = regionalDevelopmentGrant.premiumToBeVerified;
  }

}
