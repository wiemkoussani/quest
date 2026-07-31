package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.GrantSubCategoryEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
public class PrioritySectors extends FtiGrant {

  private Double investmentAmount;

  private Double benefitPercentage;

  private Double premiumToBeVerified;

  @ManyToOne
  private Parameter category;

  private GrantSubCategoryEnum subCategory;

}
