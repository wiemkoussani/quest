package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PositionCalculationFilterDto {
    private Long dealId;
    private Date date;
    private List<Long> instrumentIds;
    private List<InstrumentTypeEnum> instrumentTypes;
}
