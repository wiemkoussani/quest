package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowFieldModelDTO {

    private String label;
    private CashflowFieldTypeEnum fieldType;


}
