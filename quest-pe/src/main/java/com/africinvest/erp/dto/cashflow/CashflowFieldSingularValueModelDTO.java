package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowFieldSingularValueModelDTO {
    private String value;
    private String frenchValue;
    private MultiCurrencyAmount amountValue;
}
