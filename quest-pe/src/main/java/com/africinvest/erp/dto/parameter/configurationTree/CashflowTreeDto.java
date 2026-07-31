package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class CashflowTreeDto {

    private ArrayList<InvestementCashflowTypeDto> investementCashflowType;

    private ArrayList<InvestorCashflowTypeDto> investorCashflowType;

    private ArrayList<ParameterDto> cashflowStage;

    private ArrayList<ParameterDto> investmentRate;

    private ArrayList<ParameterDto> optionsCashflow;

    private ArrayList<CashflowFieldsDto> cashflowFields;

}
