package com.africinvest.erp.dto.financialInstrument;

import com.africinvest.erp.dto.financialInstrument.standardCharacteristic.OtherInfoDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OffBalanceSheetInstrumentDto extends InstrumentInfoDto {

  private OtherInfoDto otherInfo;

}
