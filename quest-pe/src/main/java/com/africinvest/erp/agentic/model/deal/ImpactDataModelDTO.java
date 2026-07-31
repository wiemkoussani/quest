package com.africinvest.erp.agentic.model.deal;

import com.africinvest.erp.dto.impactData.ImpactAccidentModelDto;
import com.africinvest.erp.dto.impactData.ImpactIndicatorModelDto;
import com.africinvest.erp.enumerations.EntryOrExitEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class ImpactDataModelDTO {
    private String currency;
    private EntryOrExitEnum entryOrExit;
    private String financialSector;
    private Integer year;
    private List<ImpactIndicatorModelDto> indicators;
    private List<ImpactAccidentModelDto> accidents;
}
