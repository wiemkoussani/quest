package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.InstrumentOptionDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.NominalValueDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.VotingRightDto;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActionInstrumentDto extends InstrumentInfoDto {

  private Set<NominalValueDto> nominalValues;
  private Set<VotingRightDto> votingRights;
  private Set<InstrumentOptionDto> options;


}
