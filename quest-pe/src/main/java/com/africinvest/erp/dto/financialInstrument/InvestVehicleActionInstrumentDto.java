package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.InstrumentTermDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.InvestVehicleVotingRightDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.SpecialRightsAndTermsDto;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestVehicleActionInstrumentDto extends InstrumentInfoDto {

  private InstrumentTermDto instrumentTerm;
  private Set<InvestVehicleVotingRightDto> investVehicleVotingRights;
  private Set<SpecialRightsAndTermsDto> specialRightsAndTerms;

}
