package com.africinvest.erp.dto.cashflow;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class CashflowFieldValueModelDTO {
    private CashflowFieldModelDTO cashflowField;
    private Set<CashflowFieldSingularValueModelDTO> values;
}
