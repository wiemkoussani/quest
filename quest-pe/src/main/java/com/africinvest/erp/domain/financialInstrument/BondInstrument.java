package com.africinvest.erp.domain.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.ConversionTerms;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.NominalValue;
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
public class BondInstrument extends InstrumentInfo {

  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<NominalValue> nominalValues;

  @OneToOne(mappedBy = "instrumentInfo", cascade = CascadeType.ALL)
  private ConversionTerms conversionTerms;


}
