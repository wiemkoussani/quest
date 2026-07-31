package com.africinvest.erp.domain.esg;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class APS {

  private Boolean bioConvAndSustNatResMan;

  private Boolean commHealthSafeSec;

  private Boolean culturalHeritage;

  private Boolean indigenousPeoples;

  private Boolean labAndworkCond;

  private Boolean landAquiAndInvolReset;

  private Boolean pollPrevent;

  private Boolean socialAndEnvirAssess;
}
