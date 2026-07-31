package com.africinvest.erp.service.Cashflow;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;

import java.util.List;

public interface CashflowFieldsService {
    List<CashflowFieldsLiteDto> getAllActiveAndNonPrincipalCashflowFieldsOrderBySortRank();
    List<CashflowFieldsLiteDto> getAllActiveCashflowFieldsOrderBySortRank();


    void saveCashflowFormulaField(CashflowFields cashflowFieldsDto);

    List<String> extractKeysFromFormula(String formula);
}
