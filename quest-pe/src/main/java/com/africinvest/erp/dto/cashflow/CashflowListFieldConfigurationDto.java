package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
public class CashflowListFieldConfigurationDto {

    private Long id;
    private List<InvestementCashflowTypeDto> currentTransactionTypeList;
    private InvestementCashflowTypeDto transactionTypeFilter;
    private String displayLabel;
}