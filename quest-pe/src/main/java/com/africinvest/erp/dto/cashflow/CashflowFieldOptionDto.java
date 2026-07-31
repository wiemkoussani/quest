package com.africinvest.erp.dto.cashflow;

import lombok.Data;

@Data
public class CashflowFieldOptionDto {
    private Long id;
    private String optionName;
    private int order;
    private String frenchOptionName;
    private boolean defaultValue ;
}
