package com.africinvest.erp.domain.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.InstrumentTerm;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.InvestVehicleVotingRight;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.SpecialRightsAndTerms;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class InvestVehicleActionInstrument extends InstrumentInfo {

  @OneToOne(mappedBy = "instrumentInfo", cascade = CascadeType.ALL)
  private InstrumentTerm instrumentTerm;
  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<InvestVehicleVotingRight> investVehicleVotingRights;
  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<SpecialRightsAndTerms> specialRightsAndTerms;

}
