package com.africinvest.erp.dto.financialInstrument.standardCharacteristic;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class DealInstrumentDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<InstrumentInfoDto> instruments;
}
