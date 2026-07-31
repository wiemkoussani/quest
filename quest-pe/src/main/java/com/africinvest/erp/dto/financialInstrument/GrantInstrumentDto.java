package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.GrantCharacteristicsDto;
import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.OtherInfoDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GrantInstrumentDto extends InstrumentInfoDto {

  private GrantCharacteristicsDto grantCharacteristics;

  private OtherInfoDto otherInfo;

}
