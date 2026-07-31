package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.cashflow.CashflowFieldSingularValueDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CashflowFieldValuesLiteDto {
    private Long id;
    private CashflowFieldsLiteDto cashflowField;
    private List<CashflowFieldSingularValueDto> values;
}
