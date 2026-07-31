package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.InterestDueDateDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.NominalValueDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.RepaymentDateDto;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ObligationInstrumentDto extends InstrumentInfoDto {

  private Set<NominalValueDto> nominalValues;

  private Set<InterestDueDateDto> interestDueDates;

  private Set<RepaymentDateDto> repaymentDates;


}
