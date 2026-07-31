package com.africinvest.erp.domain.esg;

import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class RiskLevels {

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter environmentalRisk;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter governanceRisk;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter socialRisk;
  
}
