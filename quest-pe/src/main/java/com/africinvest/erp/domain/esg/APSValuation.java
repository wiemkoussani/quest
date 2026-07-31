package com.africinvest.erp.domain.esg;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
@NoArgsConstructor
public class APSValuation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "bioConvAndSustNatResMan_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "bioConvAndSustNatResMan_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "bioConvAndSustNatResMan_opportunity"))
  })
  private APSItem bioConvAndSustNatResMan;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "commHealthSafeSec_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "commHealthSafeSec_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "commHealthSafeSec_opportunity"))
  })
  private APSItem commHealthSafeSec;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "culturalHeritage_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "culturalHeritage_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "culturalHeritage_opportunity"))
  })
  private APSItem culturalHeritage;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "indigenousPeoples_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "indigenousPeoples_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "indigenousPeoples_opportunity"))
  })
  private APSItem indigenousPeoples;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "labAndworkCond_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "labAndworkCond_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "labAndworkCond_opportunity"))
  })
  private APSItem labAndworkCond;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "landAquiAndInvolReset_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "landAquiAndInvolReset_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "landAquiAndInvolReset_opportunity"))
  })
  private APSItem landAquiAndInvolReset;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "pollPrevent_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "pollPrevent_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "pollPrevent_opportunity"))
  })
  private APSItem pollPrevent;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "picked", column = @Column(name = "socialAndEnvirAssess_picked")),
      @AttributeOverride(name = "risk", column = @Column(name = "socialAndEnvirAssess_risk")),
      @AttributeOverride(name = "opportunity", column = @Column(name = "socialAndEnvirAssess_opportunity"))
  })
  private APSItem socialAndEnvirAssess;

}
