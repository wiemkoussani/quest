package com.africinvest.erp.domain.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.InterestDueDate;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.NominalValue;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.RepaymentDate;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ObligationInstrument extends InstrumentInfo {

  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<NominalValue> nominalValues;

  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<InterestDueDate> interestDueDates;

  @OneToMany(mappedBy = "instrumentInfo", cascade = CascadeType.ALL, orphanRemoval = true)
  private Set<RepaymentDate> repaymentDates;


}
