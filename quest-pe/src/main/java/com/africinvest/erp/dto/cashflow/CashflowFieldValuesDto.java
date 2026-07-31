package com.africinvest.erp.dto.cashflow;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CashflowFieldValuesDto {
    private Long id;
    private CashflowFieldsDto cashflowField;
    private List<CashflowFieldSingularValueDto> values;
}
