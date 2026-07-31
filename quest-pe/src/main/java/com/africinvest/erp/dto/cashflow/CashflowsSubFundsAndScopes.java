package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class CashflowsSubFundsAndScopes {
    private List<SubFundDto> subFunds;
    private List<InvestmentScopeEnum> investmentScopes;
}
