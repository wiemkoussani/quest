package com.africinvest.erp.domain.esg;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ASDG {

  private Boolean noPoverty;

  private Boolean zeroHunger;

  private Boolean goodHealthandWellBeingforPeople;

  private Boolean qualityEducation;

  private Boolean genderEquality;

  private Boolean cleanWaterandSanitation;

  private Boolean affordableAndCleanEnergy;

  private Boolean decentWorkandEconomicGrowth;

  private Boolean industryInnovationandInfrastructure;

  private Boolean reducedInequalities;

  private Boolean sustainableCitiesandCommunities;

  private Boolean responsibleConsumptionandProduction;

  private Boolean climateAction;

  private Boolean lifeBelowWater;

  private Boolean lifeOnLand;

  private Boolean peaceJusticeandStrongInstitutions;

  private Boolean partnershipsfortheGoals;

}
