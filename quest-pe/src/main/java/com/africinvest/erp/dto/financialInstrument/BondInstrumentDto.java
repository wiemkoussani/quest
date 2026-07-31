package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.ConversionTermsDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.NominalValueDto;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BondInstrumentDto extends InstrumentInfoDto {

  private Set<NominalValueDto> nominalValues;

  private ConversionTermsDto conversionTerms;

}
