package com.africinvest.erp.domain.financialInstrument;

import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.GrantCharacteristics;
import com.africinvest.erp.domain.financialInstrument.standardCharacteristics.OtherInfo;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class GrantInstrument extends InstrumentInfo {

  @OneToOne(mappedBy = "instrumentInfo", cascade = CascadeType.ALL)
  private GrantCharacteristics grantCharacteristics;

  @OneToOne(mappedBy = "instrumentInfo", cascade = CascadeType.ALL)
  private OtherInfo otherInfo;

}
