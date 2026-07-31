package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.NominalValueDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InstrumentDetailsDto extends InstrumentInfoDto {

  private NominalValueDto nominalValue;
}
